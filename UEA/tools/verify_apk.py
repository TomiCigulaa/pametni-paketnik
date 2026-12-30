"""Check that Android packaging preserves compressed route assets."""
import gzip,json,sys,zipfile
with zipfile.ZipFile(sys.argv[1]) as apk:
    for mode in ('distance','duration'):
        for origin in range(126):
            legs=json.loads(gzip.decompress(apk.read(f'assets/routes/{mode}-{origin}.roads')))
            assert len(legs)==125
    stops=json.loads(apk.read('assets/routes/data.json'))['locations'];assert len(stops)==126
print('PASS: APK contains all 252 readable compressed road files and 126 locations')
