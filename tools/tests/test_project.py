import importlib.util
import io
import json
from pathlib import Path
import shutil
import struct
import tempfile
import unittest
from unittest.mock import patch
import zipfile
import zlib

spec = importlib.util.spec_from_file_location('check_project', Path(__file__).parents[1] / 'check_project.py')
project = importlib.util.module_from_spec(spec)
spec.loader.exec_module(project)


class PortableDocumentation(unittest.TestCase):
    def test_utf8_documents_under_windows_default_code_page(self):
        original = Path.open

        def windows_default(path, mode='r', buffering=-1, encoding=None, errors=None, newline=None):
            if 'b' not in mode and encoding in (None, 'locale'):
                encoding = 'cp1252'
            return original(path, mode, buffering, encoding, errors, newline)

        with patch.object(Path, 'open', windows_default):
            project.check(project.ROOT)


class ProjectInputs(unittest.TestCase):
    def setUp(self):
        self.temporary = tempfile.TemporaryDirectory()
        self.addCleanup(self.temporary.cleanup)
        self.root = Path(self.temporary.name)
        for name in ('gradle.properties', 'gradle/integrations.json',
                     'src/main/resources/META-INF/neoforge.mods.toml'):
            target = self.root / name
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(project.ROOT / name, target)
        self.icons = self.root / 'src/main/resources/assets/cooking_the_book/textures/gui/icons'
        self.icons.mkdir(parents=True)
        for name in ('LICENSE', 'NOTICE'):
            (self.icons / name).write_text('Fixture attribution\n', encoding='utf-8')
        self.image = self.icons / 'search-recipes.png'
        self.image.write_bytes(self.png((255, 0, 0, 255)))
        self.item = self.root / 'assets/items/cookbook.png'
        self.item.parent.mkdir(parents=True, exist_ok=True)
        self.item.write_bytes(self.png((0, 120, 0, 255)))

    @staticmethod
    def png(pixel):
        def chunk(kind, data):
            return struct.pack('>I', len(data)) + kind + data + struct.pack('>I', zlib.crc32(kind + data))
        return (b'\x89PNG\r\n\x1a\n'
                + chunk(b'IHDR', struct.pack('>IIBBBBB', 1, 1, 8, 6, 0, 0, 0))
                + chunk(b'IDAT', zlib.compress(b'\x00' + bytes(pixel))) + chunk(b'IEND', b''))

    def package(self):
        data = io.BytesIO()
        resources = self.root / 'src/main/resources'
        with zipfile.ZipFile(data, 'w') as jar:
            for path in (resources / 'assets').rglob('*'):
                if path.is_file():
                    jar.writestr(path.relative_to(resources).as_posix(), path.read_bytes())
            if self.item.is_file():
                jar.writestr('assets/cooking_the_book/textures/item/cookbook.png', self.item.read_bytes())
            logo = self.root / 'assets/logo.png'
            if logo.exists():
                jar.writestr('assets/cooking_the_book/logo.png', logo.read_bytes())
        return data

    def test_art_can_change_without_a_manifest(self):
        project.check(self.root)
        self.image.write_bytes(self.png((0, 80, 255, 255)))
        (self.icons / 'another-drawing.png').write_bytes(self.png((0, 255, 0, 255)))
        project.check(self.root)
        self.assertFalse(list(self.icons.glob('*.json')))

    def test_packaging_uses_current_images_not_an_old_drawing(self):
        with zipfile.ZipFile(self.package()) as jar:
            project.check_packaged_resources(self.root, jar)
            self.image.write_bytes(self.png((0, 80, 255, 255)))
            with self.assertRaisesRegex(ValueError, 'Packaged resource differs from source'):
                project.check_packaged_resources(self.root, jar)
        with zipfile.ZipFile(self.package()) as jar:
            project.check_packaged_resources(self.root, jar)

    def test_current_item_export_is_the_packaging_input(self):
        with zipfile.ZipFile(self.package()) as jar:
            project.check_packaged_resources(self.root, jar)
            self.item.write_bytes(self.png((0, 180, 0, 255)))
            with self.assertRaisesRegex(ValueError, 'Packaged cookbook item differs'):
                project.check_packaged_resources(self.root, jar)
        with zipfile.ZipFile(self.package()) as jar:
            project.check_packaged_resources(self.root, jar)
        self.assertFalse(list(self.item.parent.glob('*.json')))

    def test_logo_is_optional_and_uses_the_current_file(self):
        original = project.tomllib.loads
        observed = []

        def observe(raw):
            metadata = original(raw)
            observed.append(metadata['mods'][0])
            return metadata

        with patch.object(project.tomllib, 'loads', observe):
            project.check(self.root)
            self.assertNotIn('logoFile', observed[-1])
            logo = self.root / 'assets/logo.png'
            logo.parent.mkdir(exist_ok=True)
            logo.write_bytes(self.png((255, 255, 0, 255)))
            project.check(self.root)
            self.assertEqual(observed[-1]['logoFile'], 'assets/cooking_the_book/logo.png')
            self.assertFalse(observed[-1]['logoBlur'])
        with zipfile.ZipFile(self.package()) as jar:
            project.check_packaged_resources(self.root, jar)

    def test_dependency_identity_checks_remain(self):
        manifest = self.root / 'gradle/integrations.json'
        pins = project.json.loads(manifest.read_text(encoding='utf-8'))
        pins['reform']['sha256'] = 'not-a-dependency-digest'
        manifest.write_text(project.json.dumps(pins), encoding='utf-8')
        with self.assertRaisesRegex(ValueError, 'Invalid integration SHA-256'):
            project.check(self.root)

    def test_public_release_rejects_private_or_mismatched_provenance(self):
        manifest = self.root / 'gradle/integrations.json'
        pins = json.loads(manifest.read_text(encoding='utf-8'))
        reform = pins['reform']
        previous = reform['versionId']
        base = 'https://github.com/inherent-design/reform/releases/download/v0.9.1/reform-0.9.1-mc1.21.1-neoforge'
        reform.update(versionId='0.9.1', releaseVersion='0.9.1', url=base + '.jar')
        reform.pop('candidateProvenance', None)
        reform['runtime'].update(rawBaseline='0.9.1', reviewedDevelopment=[])
        reform['publicProvenance'] = {
            'source': 'a' * 40, 'handoffSha256': 'b' * 64, 'tag': 'v0.9.1',
            'sources': {'url': base + '-sources.jar', 'sha256': 'c' * 64},
            'pom': {'url': base + '.pom', 'sha256': 'd' * 64},
        }
        props = self.root / 'gradle.properties'
        props.write_text(props.read_text(encoding='utf-8').replace(
            f'reform_version={previous}', 'reform_version=0.9.1'), encoding='utf-8')
        original = json.dumps(pins)
        manifest.write_text(original, encoding='utf-8')
        project.check(self.root)
        cases = (
            ('source', 'Invalid public re:form source commit'),
            ('coordinate', 'Public re:form coordinate mismatch'),
            ('qualifier', 'Public re:form must refuse private qualifiers'),
        )
        for case, message in cases:
            with self.subTest(case=case):
                pins = project.json.loads(original)
                reform = pins['reform']
                if case == 'source':
                    reform['publicProvenance']['source'] = 'not-a-commit'
                elif case == 'coordinate':
                    reform['publicProvenance']['pom']['url'] = 'https://example.invalid/other.pom'
                else:
                    reform['runtime']['reviewedDevelopment'] = ['0.8.0-dev.6']
                manifest.write_text(project.json.dumps(pins), encoding='utf-8')
                with self.assertRaisesRegex(ValueError, message):
                    project.check(self.root)
