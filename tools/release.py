#!/usr/bin/env python3
"""Promote matching three-OS artifacts from successful main checks to a draft release."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

ROOT = Path(__file__).resolve().parents[1]
RUNNERS = ('ubuntu-24.04', 'windows-2025', 'macos-15-intel')


def command(*args):
    return subprocess.check_output(args, cwd=ROOT, text=True, encoding="utf-8").strip()


def gh_json(path):
    return json.loads(command('gh', 'api', path))


def select_run(runs, sha):
    matches = [r for r in runs if r['head_sha'] == sha and r['head_branch'] == 'main'
               and r['event'] == 'push' and r['status'] == 'completed' and r['conclusion'] == 'success']
    if not matches:
        raise ValueError('No successful main push Check run exists for this exact source')
    return max(matches, key=lambda r: r['id'])


def select_artifacts(artifacts):
    selected = []
    for runner in RUNNERS:
        matches = [a for a in artifacts if a['name'] == f'build-{runner}' and not a['expired']]
        if len(matches) != 1:
            raise ValueError(f'Missing, duplicated, or expired artifact for {runner}')
        selected.append(matches[0])
    return selected


def compare_bundles(base, names):
    result = []
    expected = set(names)
    for runner in RUNNERS:
        directory = base / runner
        actual = {p.relative_to(directory).as_posix() for p in directory.rglob('*') if p.is_file()}
        if actual != expected:
            raise ValueError(f'Unexpected artifact membership for {runner}: {actual}')
    for name in names:
        paths = [base / runner / name for runner in RUNNERS]
        if any(p.read_bytes() != paths[0].read_bytes() for p in paths[1:]):
            raise ValueError(f'Runner artifact mismatch: {name}')
        result.append(paths[0])
    return result


def main(tag, repository):
    if not re.fullmatch(r'v\d+\.\d+\.\d+', tag):
        raise ValueError('Use a release tag vX.Y.Z; development versions cannot be promoted')
    props = dict(line.split('=', 1) for line in (ROOT / 'gradle.properties').read_text(encoding="utf-8").splitlines()
                 if line and not line.startswith('#'))
    if tag != 'v' + props['mod_version']:
        raise ValueError('Tag and mod_version differ')
    sha = command('git', 'rev-parse', 'HEAD')
    if command('git', 'rev-parse', f'{tag}^{{commit}}') != sha:
        raise ValueError('Tag does not name the checked-out commit')
    # Paginate without treating an authentication/network error as an absent release.
    releases = json.loads(command('gh', 'api', '--paginate', '--slurp', f'repos/{repository}/releases'))
    if any(r['tag_name'] == tag for page in releases for r in page):
        raise ValueError('Release already exists; inspect its assets before any retry')
    data = gh_json(f'repos/{repository}/actions/workflows/build.yml/runs?head_sha={sha}&per_page=100')
    run = select_run(data['workflow_runs'], sha)
    pages = json.loads(command('gh', 'api', '--paginate', '--slurp',
                              f"repos/{repository}/actions/runs/{run['id']}/artifacts"))
    artifacts = select_artifacts([a for page in pages for a in page['artifacts']])
    base = ROOT / 'build/release'
    if base.exists():
        raise ValueError('build/release already exists; inspect the previous attempt first')
    for runner, artifact in zip(RUNNERS, artifacts):
        subprocess.run(['gh', 'run', 'download', str(run['id']), '--repo', repository,
                        '--name', artifact['name'], '--dir', str(base / runner)], cwd=ROOT, check=True)
    stem = f"cooking-the-book-{props['mod_version']}"
    files = compare_bundles(base, [stem + '.jar', stem + '-sources.jar'])
    manifest = base / 'SHA256SUMS'
    manifest.write_text(''.join(f'{hashlib.sha256(p.read_bytes()).hexdigest()}  {p.name}\n' for p in files), encoding='utf-8', newline='\n')
    notes = base / 'release-notes.md'
    notes.write_text(command('git-cliff', '--config', 'cliff.toml', '--offline', '--no-exec', '--latest')
                     + f"\nChecked source: {sha}\nCheck run: https://github.com/{repository}/actions/runs/{run['id']}\n", encoding="utf-8", newline="\n")
    subprocess.run(['gh', 'release', 'create', tag, '--repo', repository, '--verify-tag', '--draft',
                    '--title', f'Cooking: The Book {props["mod_version"]}', '--notes-file', str(notes),
                    *map(str, files), str(manifest)], cwd=ROOT, check=True)
    print('Draft created. Inspect its source, assets, and notes before publishing.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('tag')
    parser.add_argument('--repository', default='inherent-design/cooking-the-book')
    args = parser.parse_args()
    try:
        main(args.tag, args.repository)
    except (ValueError, OSError, subprocess.CalledProcessError) as error:
        parser.exit(1, f'Release promotion stopped: {error}\nInspect any partial release before retrying.\n')
