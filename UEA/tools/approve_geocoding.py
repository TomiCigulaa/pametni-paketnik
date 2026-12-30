"""Finalize exact matches and explicitly reviewed OSM candidates."""
import json
from pathlib import Path
root=Path(__file__).resolve().parents[1]
reviews=json.loads((root/'local/geocoding-review.json').read_text())
overrides=json.loads((root/'data/geocoding-overrides.json').read_text()) if (root/'data/geocoding-overrides.json').exists() else {}
result=[]
for r in reviews:
    candidates=r.pop('candidates');override=overrides.get(str(r['id']))
    if override:
        match=override['match'];note=override['reason']
    elif candidates and candidates[0]['exact']:
        match=candidates[0];note='Exact street, house number and settlement in the local geocoding index.'
    else:raise ValueError(f"Review required for {r['id']} {r['city']} {r['address']}")
    result.append(dict(r,lat=match['lat'],lon=match['lon'],geocoding=dict(source_id=match['osm_id'],street=match['street'],number=match['number'],city=match['city'],note=note)))
(root/'data/locations.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n')
print('Finalized',len(result),'locations')
