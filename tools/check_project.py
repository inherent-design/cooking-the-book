#!/usr/bin/env python3
"""Check portable docs, integration metadata, and optionally the built artifacts."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import tomllib
from urllib.parse import unquote
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def require(condition, message):
    if not condition:
        raise ValueError(message)


def check_packaged_resources(root, jar):
    resource_root = root / 'src/main/resources'
    names = set(jar.namelist())
    for directory in ('assets/cooking_the_book', 'data/cooking_the_book'):
        for asset in (resource_root / directory).rglob('*'):
            if asset.is_file():
                name = asset.relative_to(resource_root).as_posix()
                require(name in names, f'Resource missing from product: {name}')
                require(jar.read(name) == asset.read_bytes(), f'Packaged resource differs from source: {name}')
    item = root / 'assets/items/cookbook.png'
    name = 'assets/cooking_the_book/textures/item/cookbook.png'
    require(item.is_file(), 'Cookbook item export missing: assets/items/cookbook.png')
    require(name in names, 'Cookbook item texture missing from product')
    require(jar.read(name) == item.read_bytes(), 'Packaged cookbook item differs from assets/items/cookbook.png')
    logo = root / 'assets/logo.png'
    if logo.is_file():
        name = 'assets/cooking_the_book/logo.png'
        require(name in names, 'Logo missing from product')
        require(jar.read(name) == logo.read_bytes(), 'Packaged logo differs from assets/logo.png')


def check(root, artifacts=False):
    properties = dict(
        line.split('=', 1) for line in (root / 'gradle.properties').read_text(encoding="utf-8").splitlines()
        if line and not line.startswith('#')
    )
    raw = (root / 'src/main/resources/META-INF/neoforge.mods.toml').read_text(encoding="utf-8")
    for key in ('mod_version', 'minecraft_version', 'neo_minimum', 'fml_minimum'):
        raw = raw.replace('${' + ('version' if key == 'mod_version' else key) + '}', properties[key])
    raw = raw.replace('${menu_logo}', 'logoFile="assets/cooking_the_book/logo.png"\nlogoBlur=false'
                      if (root / 'assets/logo.png').is_file() else '')
    pins = json.loads((root / 'gradle/integrations.json').read_text(encoding="utf-8"))
    for pin in pins.values():
        raw = raw.replace('${' + pin['runtime']['modId'] + '_range}', pin['runtime']['range'])
    metadata = tomllib.loads(raw)
    require(metadata['loaderVersion'] == f"[{properties['fml_minimum']},5)", 'FML minimum mismatch')
    require(metadata['mods'][0]['modId'] == 'cooking_the_book', 'Unexpected mod ID')
    dependencies = {d['modId']: d for d in metadata['dependencies']['cooking_the_book']}
    require(set(dependencies) == {'minecraft', 'neoforge', 'kaleidoscope_cookery', 'diegesis', 'reform'},
            'Required integration set changed; review target policy')
    require(all(d['type'] == 'required' and d['side'] == 'BOTH' for d in dependencies.values()),
            'Integrations must be required on both sides')
    require(properties['minecraft_version'] == '1.21.1', 'Unexpected game target')
    require(dependencies['minecraft']['versionRange'] == f"[{properties['minecraft_version']}]", 'Minecraft metadata differs from its target owner')
    require(dependencies['neoforge']['versionRange'] == f"[{properties['neo_minimum']},21.2)",
            'NeoForge range must remain in the selected game family')
    require(dependencies['diegesis']['versionRange'] == '[1.0.0-beta.23,1.0.0)' and pins['diegesis-api']['runtime']['kind'] == 'diegesis-beta',
            'Diegesis beta attempts must match the selected stream and early qualifier guard')
    require(pins['kaleidoscope-cookery']['versionId'] == properties['cookery_version'], 'Cookery pin mismatch')
    require(pins['diegesis-api']['versionId'] == properties['diegesis_version'], 'Diegesis pin mismatch')
    require(pins['reform']['versionId'] == properties['reform_version'], 're:form pin mismatch')
    for name, pin in pins.items():
        require(re.fullmatch('[0-9a-f]{64}', pin['sha256']), 'Invalid integration SHA-256')
        require(pin['url'].startswith(('https://cdn.modrinth.com/',
                                      'https://github.com/inherent-design/reform/releases/download/')),
                'Unexpected binary provenance')
        if name == 'reform':
            require(not pin['runtime'].get('reviewedDevelopment'), 'Public re:form must refuse private qualifiers')
            require('candidateProvenance' not in pin and 'repositoryProperty' not in pin, 'Private re:form provisioning is retired')
            provenance = pin['publicProvenance']
            require(re.fullmatch('[0-9a-f]{40}', provenance['source']), 'Invalid public re:form source commit')
            require(re.fullmatch('[0-9a-f]{64}', provenance['handoffSha256']), 'Invalid public re:form handoff digest')
            base = f"https://github.com/inherent-design/reform/releases/download/v{pin['versionId']}/reform-{pin['versionId']}-mc1.21.1-neoforge"
            require(pin['url'] == base + '.jar' and provenance['tag'] == 'v' + pin['versionId'], 'Public re:form coordinate mismatch')
            for role, suffix in [('sources', '-sources.jar'), ('pom', '.pom')]:
                artifact = provenance[role]
                require(artifact['url'] == base + suffix, 'Public re:form coordinate mismatch')
                require(re.fullmatch('[0-9a-f]{64}', artifact['sha256']), 'Invalid public re:form artifact digest')
    for doc in [*root.glob('*.md'), *root.glob('docs/**/*.md')]:
        text = doc.read_text(encoding="utf-8")
        for link in re.findall(r'\]\(([^)]+)\)', text):
            target = link.split('#')[0]
            if not target or '://' in target or target.startswith('mailto:'):
                continue
            require(not Path(target).is_absolute(), f'{doc.name}: machine-local link')
            require((doc.parent / unquote(target)).exists(), f'{doc.name}: missing link {link}')
    icon_root = root / 'src/main/resources/assets/cooking_the_book/textures/gui/icons'
    if icon_root.exists():
        require((icon_root / 'LICENSE').is_file(), 'Icon license missing')
        require((icon_root / 'NOTICE').is_file(), 'Icon attribution missing')
    if artifacts:
        stem = f"cooking-the-book-{properties['mod_version']}"
        product = root / f'build/libs/{stem}.jar'
        source = root / f'build/libs/{stem}-sources.jar'
        for path in (product, source):
            require(path.is_file(), f'Missing artifact: {path}')
            with zipfile.ZipFile(path) as jar:
                require(jar.testzip() is None, f'Corrupt archive: {path}')
                names = jar.namelist()
                require(not any('ApiContract' in n or 'DependencyAdmission' in n or 'RuntimeAdmissionChecks' in n or 'IngredientAllocationChecks' in n or 'BookGeometryChecks' in n or '/nativetest/' in n for n in names),
                        'Integration probe leaked into product')
                require(not any(n.startswith(('com/', 'net/')) or n.endswith('.jar') for n in names),
                        'Foreign classes or nested dependency JAR in product')
                if path == product:
                    check_packaged_resources(root, jar)
                    require('design/inherent/cooking_the_book/CookingTheBook.class' in names, 'Entrypoint missing')
                    require(jar.read('META-INF/neoforge.mods.toml').decode() == raw, 'Packaged metadata mismatch')
                    require(jar.read('LICENSE') == (root / 'LICENSE').read_bytes(), 'License missing or changed')
                    require('META-INF/cooking-the-book-dependencies.properties' in names, 'Runtime contracts missing')
            print(f'{path.name}: SHA-256 {hashlib.sha256(path.read_bytes()).hexdigest()}')
    print('Project checks passed.')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--artifacts', action='store_true', help='Inspect built product and source JARs')
    arguments = parser.parse_args()
    try:
        check(ROOT, arguments.artifacts)
    except (ValueError, OSError, KeyError, zipfile.BadZipFile) as error:
        parser.exit(1, f'Project check failed: {error}\n')
