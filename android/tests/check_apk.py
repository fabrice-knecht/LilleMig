"""Check the packaged page against the exact release input (no SDK required)."""
from pathlib import Path
import sys
import zipfile

source = Path(__file__).resolve().parents[2] / 'lillemig.html'
with zipfile.ZipFile(sys.argv[1]) as apk:
    if apk.namelist().count('assets/lillemig.html') != 1:
        sys.exit('Expected one assets/lillemig.html')
    if apk.read('assets/lillemig.html') != source.read_bytes():
        sys.exit('Packaged HTML differs from release source')
    for name in ('AndroidManifest.xml', 'classes.dex'):
        if name not in apk.namelist():
            sys.exit('Missing ' + name)
print('Packaged HTML matches release source byte for byte.')
