"""Create a reproducible source submission without local configuration or credentials."""
import subprocess,sys
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
root=Path(__file__).resolve().parents[2];out=root/'UEA/dist';out.mkdir(exist_ok=True)
subprocess.run([sys.executable,str(root/'UEA/tools/verify_data.py')],check=True)
excluded={'.git','.gradle','.idea','build','local','dist','__pycache__'}
with ZipFile(out/'DeltaForce_UEA.zip','w',ZIP_DEFLATED) as z:
    for scope in ('PJ','UEA'):
        for p in (root/scope).rglob('*'):
            rel=p.relative_to(root)
            if not p.is_file() or any(s in excluded for s in rel.parts):continue
            if p.name in ('local.properties','gradle.properties') or p.name.startswith('.env'):continue
            z.write(p,str(rel))
    for p in (root/'UEA/results').glob('*.txt'):z.write(p,'results/'+p.name)
print(out/'DeltaForce_UEA.zip')
