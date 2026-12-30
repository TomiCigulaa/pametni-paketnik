import json,re,urllib.request,urllib.parse,os
from pathlib import Path
root=Path(__file__).resolve().parents[1]
rows=json.loads((root/'data/locations-source.json').read_text());result=[]
for row in rows:
    m=re.match(r'^(.*?)\s+(\d+\s*[A-Za-z]?)$',row['address'])
    if not m:raise ValueError(row)
    city={'Izola/Isola':'Izola','Lendava/Lendva':'Lendava','Ljubljana - Črnuče':'Ljubljana','Ljubljana - Polje':'Ljubljana','Ljubljana - Šentvid':'Ljubljana'}.get(row['city'],row['city'])
    url=os.environ.get('GEOCODER_URL','http://127.0.0.1:8091')+'/search?'+urllib.parse.urlencode(dict(street=m[1],number=m[2],city=city))
    with urllib.request.urlopen(url) as r:c=json.load(r)
    result.append(dict(row,candidates=c))
(root/'local/geocoding-review.json').write_text(json.dumps(result,ensure_ascii=False,indent=2))
print('Exact',sum(bool(r['candidates']) and r['candidates'][0]['exact'] for r in result),'/',len(result))
for r in result:
 if not r['candidates'] or not r['candidates'][0]['exact']: print(r['id'],r['city'],r['address'],[(x['street'],x['number'],x['city'],x['score']) for x in r['candidates'][:2]])
