import csv,json,statistics
from pathlib import Path
root=Path(__file__).resolve().parents[1]
lines=['# Rezultati benchmarkov','','Ekipa DeltaForce. 30 ponovitev na instanco, populacija 100, PMX 0,8, mutacija 0,1. Seme 123 na začetku vsake serije.','','| Instanca | Najboljše | Povprečje | Standardni odklon |','|---|---:|---:|---:|']
for name in ['bays29','eil101','a280','pr1002','dca1389']:
    values=list(map(float,(root/f'results/DeltaForce_{name}.txt').read_text().splitlines()))
    assert len(values)==30
    lines.append(f'| {name} | {min(values):.1f} | {statistics.mean(values):.1f} | {statistics.pstdev(values):.1f} |')
lines+=['','Vrednosti so dolžine po pravilih posamezne TSPLIB instance. Semena in nastavitve zagotavljajo ponovljivost. Pri večjih instancah dobljene poti niso blizu dokazano optimalnim rešitvam; ta osnovni GA s predpisanimi operatorji nima lokalnega izboljševanja.']
(root/'BENCHMARKS.md').write_text('\n'.join(lines)+'\n')
