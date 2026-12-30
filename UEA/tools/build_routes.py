"""Fetch both directed matrices and all directed road geometries from local OSRM."""
import hashlib
import gzip
import json,urllib.request,urllib.parse,time,math
from pathlib import Path
root=Path(__file__).resolve().parents[1]
assets=root.parent/'PJ/app/src/main/assets/routes'
locations=json.loads((root/'data/locations.json').read_text())
coords=';'.join(f"{p['lon']},{p['lat']}" for p in locations)
n=len(locations);assert n==126
assets.mkdir(parents=True,exist_ok=True)
def get(url):
    with urllib.request.urlopen(url,timeout=120) as r:data=json.load(r)
    if data['code']!='Ok':raise ValueError(data)
    return data
source_digest=hashlib.sha256()
with (root/'local/slovenia.osm.pbf').open('rb') as source:
    for chunk in iter(lambda:source.read(1024*1024),b''):source_digest.update(chunk)
roads={}
for mode,port in [('distance',5001),('duration',5002)]:
    table=get(f'http://127.0.0.1:{port}/table/v1/driving/{coords}?annotations=distance,duration')
    weights=table['distances' if mode=='distance' else 'durations']
    assert len(weights)==n and all(len(row)==n for row in weights)
    assert all(v is not None and math.isfinite(v) and v>=0 for row in weights for v in row)
    text=f'NAME: direct4me_{mode}\nTYPE: ATSP\nDIMENSION: {n}\nEDGE_WEIGHT_TYPE: EXPLICIT\nEDGE_WEIGHT_FORMAT: FULL_MATRIX\nEDGE_WEIGHT_SECTION\n'
    text+='\n'.join(' '.join(str(v) for v in row) for row in weights)+'\nEOF\n'
    (root/f'data/{mode}.tsp').write_text(text);(assets/f'{mode}.tsp').write_text(text)
    fingerprint=hashlib.sha256((coords+mode+source_digest.hexdigest()+(root/f'local/{mode}/car.lua').read_text()).encode()).hexdigest()[:12]
    cache=root/f'local/roads-{mode}-{fingerprint}.json'
    legs=json.loads(cache.read_text()) if cache.exists() else {}
    for i,a in enumerate(locations):
        for j,b in enumerate(locations):
            if i==j:continue
            key=f'{i}-{j}'
            if key not in legs:
                c=f"{a['lon']},{a['lat']};{b['lon']},{b['lat']}"
                route=get(f'http://127.0.0.1:{port}/route/v1/driving/{c}?overview=simplified&geometries=geojson&steps=false')['routes'][0]
                assert route['weight_name']==mode, route['weight_name']
                legs[key]={k:route[k] for k in ('distance','duration')}
                legs[key]['coordinates']=route['geometry']['coordinates']
            value=legs[key][mode]
            assert abs(value-weights[i][j])<1.1,(mode,i,j,value,weights[i][j])
        if i%10==0:
            cache.write_text(json.dumps(legs,separators=(',',':')));print(mode,i+1,'/',n,flush=True)
    cache.write_text(json.dumps(legs,separators=(',',':')));roads[mode]=legs
for mode, legs in roads.items():
    for i in range(n):
        payload={key:value for key,value in legs.items() if key.startswith(f'{i}-')}
        (assets/f'{mode}-{i}.roads').write_bytes(gzip.compress(json.dumps(payload,separators=(',',':')).encode(),mtime=0))
(assets/'data.json').write_text(json.dumps(dict(locations=locations,source='GURS CC-BY-4.0 (addresses), OpenStreetMap contributors / Geofabrik (roads)' ,licenses={'addresses':'GURS CC-BY-4.0','roads':'OpenStreetMap ODbL 1.0'},profiles=['distance','duration']),ensure_ascii=False))
print('Complete',len(roads['distance']),len(roads['duration']))
