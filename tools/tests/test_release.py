"""Caller release gates use the pinned shared implementation; no GitHub writes."""
from copy import deepcopy
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import Mock
import zipfile

from mc_mod_workflows.checking import tooling_identity
from mc_mod_workflows.io import Refused, digest, hashes
from mc_mod_workflows.project import artifact_selection, load, targets, version
from mc_mod_workflows.releasing import eligible, select_checks, validate_bundle

ROOT = Path(__file__).resolve().parents[2]


class ReleaseGates(unittest.TestCase):
    def setUp(self):
        self.config = load(ROOT)
        self.repository = self.config['project']['repository']
        self.sha = 'a' * 40
        self.run = dict(id=12, run_attempt=1, head_sha=self.sha, head_branch='main', event='push',
                        status='completed', conclusion='success', path='.github/workflows/build.yml',
                        head_repository={'full_name': self.repository})
        names = ['check-' + r for r in self.config['checks']['runners']] + ['security-review']
        self.artifacts = [dict(id=i + 100, name=n, expired=False, size_in_bytes=42,
                               digest='sha256:' + 'b' * 64, workflow_run={'head_sha': self.sha})
                          for i, n in enumerate(names)]
        self.api = Mock(repository=self.repository)
        self.api.api.side_effect = lambda p: ({'total_count': len(self.artifacts), 'artifacts': self.artifacts}
                                             if '/artifacts?' in p else deepcopy(self.run))

    def test_only_exact_successful_origin_main_push_is_eligible(self):
        for field, value in [('head_sha', 'b' * 40), ('head_branch', 'feature'), ('event', 'pull_request'),
                             ('status', 'in_progress'), ('conclusion', 'failure'),
                             ('path', '.github/workflows/other.yml'),
                             ('head_repository', {'full_name': 'fork/mod'})]:
            with self.subTest(field=field), self.assertRaises(Refused):
                eligible({**self.run, field: value}, self.repository, self.sha, 'main', 'build.yml')
        eligible(self.run, self.repository, self.sha, 'main', 'build.yml')

    def test_missing_expired_duplicate_or_foreign_runner_artifact_refuses(self):
        self.assertEqual(len(select_checks(self.api, self.config, self.sha, 12)['artifacts']), 4)
        good = deepcopy(self.artifacts)
        for bad in [good[:-1], [*good, good[0]], [{**a, 'expired': True} for a in good],
                    [{**a, 'workflow_run': {'head_sha': 'b' * 40}} for a in good]]:
            self.artifacts = bad
            with self.assertRaises(Refused):
                select_checks(self.api, self.config, self.sha, 12)

    def test_caller_selects_only_its_real_binary_and_source_with_target_names(self):
        current = version(ROOT, self.config)
        selected = artifact_selection(self.config, targets(ROOT, self.config), current)
        self.assertEqual([r['input'] for r in selected],
                         [f'build/libs/cooking-the-book-{current}.jar',
                          f'build/libs/cooking-the-book-{current}-sources.jar'])
        self.assertEqual([r['filename'] for r in selected],
                         [f'cooking-the-book-{current}-mc1.21.1-neoforge.jar',
                          f'cooking-the-book-{current}-mc1.21.1-neoforge-sources.jar'])
        self.assertEqual(len({r['filename'] for r in selected}), 2)
        self.assertEqual(self.config['providers'], {'enabled': False})

    def test_shared_bundle_validation_rejects_changed_bytes_and_extra_members(self):
        # Synthetic trust envelope and tiny archives exercise validation, not a real release.
        runner = 'macos-15-intel'
        current = version(ROOT, self.config)
        selected_targets = targets(ROOT, self.config)
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / 'bundle').mkdir()
            result = dict(schemaVersion=1, kind='check', status='succeeded',
                          source=dict(repository=self.repository, sha=self.sha, ref='refs/heads/main',
                                      event='push', run=dict(id=12, attempt=1), dirty=False),
                          tooling=tooling_identity(self.config), configurationDigest=digest(self.config),
                          runner=runner, profile='release', version=current, targets=selected_targets,
                          checks=[], artifacts=[], inventories=[], diagnostics=[],
                          environment=dict(python='fixture', system='fixture', release='fixture',
                                           machine='fixture', java=[]), omissions=['Synthetic unit fixture'])
            for step in self.config['checks']['steps']:
                active = runner in step['runners']
                result['checks'].append(dict(id=step['id'], argv=step['argv'],
                                             status='succeeded' if active else 'skipped',
                                             exitCode=0 if active else None, seconds=0 if active else None))
            for selected in artifact_selection(self.config, selected_targets, current):
                path = root / 'bundle' / selected['filename']
                with zipfile.ZipFile(path, 'w') as archive:
                    if selected['role'] == 'binary':
                        archive.writestr('META-INF/neoforge.mods.toml',
                                         f'[[mods]]\nmodId="cooking_the_book"\nversion="{current}"\n')
                    else:
                        archive.writestr('fixture/Example.java', 'class Example {}')
                result['artifacts'].append(dict(path='bundle/' + selected['filename'], **hashes(path),
                                                **{k: selected[k] for k in ['filename', 'role', 'target']}))
            (root / 'check-result.json').write_text(json.dumps(result), encoding='utf-8')
            selection = dict(sha=self.sha, runId=12, runAttempt=1)
            validate_bundle(ROOT, self.config, selection, runner, root)
            payload = root / result['artifacts'][0]['path']
            original = payload.read_bytes()
            payload.write_bytes(original + b'changed')
            with self.assertRaises(Refused):
                validate_bundle(ROOT, self.config, selection, runner, root)
            payload.write_bytes(original)
            (root / 'bundle' / 'foreign.jar').write_bytes(b'extra')
            with self.assertRaises(Refused):
                validate_bundle(ROOT, self.config, selection, runner, root)


if __name__ == '__main__':
    unittest.main()
