"""Keep the caller data and generated entry points coherent with its selected tooling."""
from pathlib import Path
import unittest

from mc_mod_workflows.project import load, properties, targets, version
from mc_mod_workflows.wrappers import render

ROOT = Path(__file__).resolve().parents[2]


class WorkflowConfiguration(unittest.TestCase):
    def test_game_and_version_have_the_original_properties_owner(self):
        config = load(ROOT)
        props = properties(ROOT / 'gradle.properties')
        self.assertEqual(version(ROOT, config), props['mod_version'])
        selected = targets(ROOT, config)
        self.assertEqual(len(selected), 1)
        self.assertEqual(selected[0]['game'], props['minecraft_version'])
        self.assertEqual((selected[0]['loader'], selected[0]['java']), ('neoforge', 21))
        self.assertEqual(config['security']['policy'], 'security-policy.json')
        self.assertEqual(config['security']['inventories'], ['gradle.lockfile'])

    def test_checked_in_wrappers_match_the_single_pinned_configuration(self):
        config = load(ROOT)
        for name, expected in render(config).items():
            with self.subTest(workflow=name):
                self.assertEqual((ROOT / '.github/workflows' / name).read_text(encoding='utf-8'), expected)
        self.assertEqual(config['release']['mode'], 'draft')
        self.assertEqual(config['providers'], {'enabled': False})


if __name__ == '__main__':
    unittest.main()
