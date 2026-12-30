"""Join the public CC-BY-4.0 GURS CSV mirror into a local geocoding index."""
import csv,json
from pathlib import Path
root=Path(__file__).resolve().parents[1]
def read(name):return csv.DictReader(open(root/f'local/gurs-{name}.csv',encoding='utf-8-sig'))
streets={r['EID_ULICA']:r['NAZIV'] for r in read('streets')}
settlements={r['EID_NASELJE']:r['NAZIV'] for r in read('settlements')}
rows=[]
for r in read('addresses'):
    city=settlements.get(r['EID_NASELJE'],'')
    rows.append(dict(osm_id='GURS:'+r['EID_HISNA_STEVILKA'],street=streets.get(r['EID_ULICA'],city),number=r['HS_STEVILKA']+r['HS_DODATEK'],city=city,postcode='',lon=float(r['X']),lat=float(r['Y'])))
(root/'local/gurs-index.json').write_text(json.dumps(rows,ensure_ascii=False))
print('GURS addresses',len(rows))
