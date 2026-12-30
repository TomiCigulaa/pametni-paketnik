"""Validate deliverables independently from Android and GA implementations."""
import gzip,json,math
from pathlib import Path
root=Path(__file__).resolve().parents[1];assets=root.parent/'PJ/app/src/main/assets/routes'
locations=json.loads((assets/'data.json').read_text())['locations'];assert len(locations)==126
assert len({r['id'] for r in locations})==126
assert [r['id'] for r in locations]==list(range(1,127))
assert [(r['city'],r['address']) for r in locations]==[(r['city'],r['address']) for r in json.loads((root/'data/locations-source.json').read_text())]
assert len({(r['city'],r['address']) for r in locations})==126
for r in locations:assert 45<r['lat']<47 and 13<r['lon']<17
for mode in ('distance','duration'):
    lines=(assets/f'{mode}.tsp').read_text().split('EDGE_WEIGHT_SECTION\n')[1].split('EOF')[0].split()
    numbers=list(map(float,lines));assert len(numbers)==126**2
    assert all(math.isfinite(x) and x>=0 for x in numbers)
    asym=sum(numbers[i*126+j]!=numbers[j*126+i] for i in range(126) for j in range(i))
    assert asym>0
    points=0
    for i in range(126):
        assert numbers[i*126+i]==0
        legs=json.loads(gzip.decompress((assets/f'{mode}-{i}.roads').read_bytes()))
        assert len(legs)==125
        for j in range(126):
            if i==j:continue
            leg=legs[f'{i}-{j}'];assert abs(leg[mode]-numbers[i*126+j])<1.1
            assert leg['distance']>0 and leg['duration']>0 and len(leg['coordinates'])>=2
            points+=len(leg['coordinates'])
    print(mode, 'asymmetric pairs',asym,'geometry points',points)
for name in ('bays29','eil101','a280','pr1002','dca1389'):
    lines=(root/f'results/DeltaForce_{name}.txt').read_text().splitlines();assert len(lines)==30
    assert all(math.isfinite(float(x)) and float(x)>0 for x in lines)
print('PASS: all locations, both matrices, 31500 directed roads, 150 benchmark results')
