"""Summarize measured real-problem results without substituting for raw files."""
import csv,statistics,json
from pathlib import Path
root=Path(__file__).resolve().parents[1]
summary=['# Izbira nastavitev','','Za primerjavo so uporabljena enaka semena 123–132 in enak proračun 126000 ovrednotenj. Priporočilo temelji na povprečju desetih ponovitev. Časi merijo računalnik, izvajanje na telefonu je preverjeno ločeno.','']
for mode,unit,scale in [('distance','km',1000),('duration','h',3600)]:
    groups=[]
    for p in (root/'experiments').glob(mode+'-*.csv'):
        rows=list(csv.DictReader(p.open()));assert len(rows)==10
        assert [int(r['seed']) for r in rows]==list(range(123,133))
        assert all(int(r['evaluations'])==126000 for r in rows)
        avg=statistics.mean(float(r['value']) for r in rows)
        groups.append((avg,rows[0],min(float(r['value']) for r in rows)))
    assert len(groups)==7
    avg,r,best=min(groups,key=lambda g:g[0])
    summary.append(f"Za cilj **{mode}** je bilo najmanjše povprečje doseženo pri populaciji {r['population']}, križanju {r['crossover']} in mutaciji {r['mutation']}. Povprečje je {avg/scale:.2f} {unit}, najboljši rezultat te nastavitve pa {best/scale:.2f} {unit}.")
    summary.append('')
summary+=['Nastavitve v aplikaciji ostanejo privzeto 100, 0,8 in 0,1 za primerljivost s šolsko osnovo. Uporabnik lahko vnese zgornje nastavitve. Poskusi ne dokazujejo splošne premoči nastavitev na drugih podmnožicah lokacij ali pri drugačnem proračunu.','']
(root/'experiments/INTERPRETATION.md').write_text('\n'.join(summary))
print('\n'.join(summary))
