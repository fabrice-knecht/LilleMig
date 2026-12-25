"""Offline source checks; CI additionally inspects the compiled APK."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
NS = '{http://schemas.android.com/apk/res/android}'

class OfflineApp(unittest.TestCase):
    def test_manifest(self):
        path = ROOT / 'src/main/AndroidManifest.xml'
        self.assertTrue(path.is_file(), 'missing Android manifest')
        tree = ET.parse(path)
        self.assertFalse(any('permission' in e.tag for e in tree.iter()))
        self.assertEqual(tree.find('application').get(NS+'usesCleartextTraffic'), 'false')
        self.assertEqual(len(tree.findall('application/activity')), 1)

if __name__ == '__main__':
    unittest.main()
