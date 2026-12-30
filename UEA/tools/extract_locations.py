"""Recreate source list from pdftotext -layout output of the supplied PDF."""
import json,re,subprocess,sys
from pathlib import Path
text=subprocess.check_output(['pdftotext','-layout',sys.argv[1],'-'],text=True)
rows=[]
for line in text.splitlines():
    if not re.search(r'\d{4}\s*$',line):continue
    parts=re.split(r'  +',line.strip())
    rows.append(dict(id=len(rows)+1,city=parts[0],address=parts[1],postcode=parts[-1],description=parts[2] if len(parts)>4 else ''))
assert len(rows)==126
Path(sys.argv[2]).write_text(json.dumps(rows,ensure_ascii=False,indent=2)+'\n')
