"""Cooking's exact policy and pin-completeness gates run through shared security."""
from copy import deepcopy
from datetime import date
import unittest

from mc_mod_workflows.security import required_maven_packages, review


class SecurityGates(unittest.TestCase):
    def setUp(self):
        self.pins = {'integration': {'project': 'test', 'versionId': 'pin'}}
        self.finding = dict(VulnerabilityID='CVE-EXAMPLE', PkgName='native:library', InstalledVersion='1', Severity='HIGH')
        self.report = {'SchemaVersion': 2, 'Results': [{'Target': 'gradle.lockfile',
                       'Packages': [{'Name': 'maven.modrinth:test', 'Version': 'pin'}],
                       'Vulnerabilities': [self.finding]}]}
        self.policy = {'schemaVersion': 1, 'providedRuntime': [dict(id='CVE-EXAMPLE', package='native:library',
                       version='1', owner='native runtime', expires='2027-01-01')]}

    def review(self, report=None, today=date(2026, 12, 8)):
        return review(report or self.report, self.policy, ['gradle.lockfile'],
                      policy_format='exact-advisories-v1', required_packages=required_maven_packages(self.pins),
                      today=today)

    def test_exact_provided_finding_remains_visible_with_owner_and_expiry(self):
        result = self.review()
        self.assertEqual(result['status'], 'PASS')
        self.assertEqual(result['blockingFindings'], 0)
        self.assertEqual(result['providedAdvisories'], 1)
        row = result['findings'][0]
        self.assertEqual((row['disposition'], row['owner'], row['expires']),
                         ('provided-advisory', 'native runtime', '2027-01-01'))

    def test_changed_id_package_version_or_expiry_blocks(self):
        for update in [{'VulnerabilityID': 'NEW'}, {'PkgName': 'different:library'}, {'InstalledVersion': '2'}]:
            self.report['Results'][0]['Vulnerabilities'] = [{**self.finding, **update}]
            with self.subTest(update=update):
                self.assertEqual(self.review()['blockingFindings'], 1)
        self.report['Results'][0]['Vulnerabilities'] = [self.finding]
        self.assertEqual(self.review(today=date(2027, 1, 2))['blockingFindings'], 1)

    def test_unreviewed_lower_severity_is_not_silently_allowed(self):
        for severity in ['LOW', 'MEDIUM', 'UNKNOWN']:
            self.report['Results'][0]['Vulnerabilities'] = [{**self.finding, 'VulnerabilityID': 'NEW', 'Severity': severity}]
            with self.subTest(severity=severity):
                self.assertEqual(self.review()['status'], 'FAIL')

    def test_empty_incomplete_or_foreign_inventory_refuses(self):
        good = deepcopy(self.report)
        for results in [[], [{**good['Results'][0], 'Packages': []}],
                        [{**good['Results'][0], 'Packages': [{'Name': 'unrelated', 'Version': '1'}]}],
                        [{**good['Results'][0], 'Target': 'foreign.lockfile'}]]:
            with self.subTest(results=results), self.assertRaises(ValueError):
                self.review({'SchemaVersion': 2, 'Results': results})

    def test_malformed_or_duplicate_advisory_refuses(self):
        for change in [lambda p: p['providedRuntime'][0].pop('owner'),
                       lambda p: p['providedRuntime'][0].update(expires='never'),
                       lambda p: p['providedRuntime'].append(dict(p['providedRuntime'][0]))]:
            self.setUp()
            change(self.policy)
            with self.assertRaises(ValueError):
                self.review()


if __name__ == '__main__':
    unittest.main()
