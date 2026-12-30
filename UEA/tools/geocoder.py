"""Local geocoding API. Exact addresses and ranked review candidates."""
import json,re,unicodedata,argparse
from http.server import BaseHTTPRequestHandler,HTTPServer
from urllib.parse import urlparse,parse_qs
from rapidfuzz.fuzz import ratio

def norm(s):return re.sub(r'[^a-z0-9]','',unicodedata.normalize('NFKD',s.split('/')[0].strip().lower()).encode('ascii','ignore').decode())
def lookup(records,street,number,city):
    ns,nn,nc=norm(street),norm(number),norm(city)
    candidates=[]
    for r in (records.get(nn,[]) if isinstance(records,dict) else records):
        if norm(r['number'])!=nn:continue
        sr=ratio(ns,norm(r['street']));cr=ratio(nc,norm(r['city'])) if r['city'] else 0
        score=.75*sr+.25*cr
        if sr>=65:candidates.append(dict(r,score=round(score,2),exact=(ns==norm(r['street']) and nc==norm(r['city']))))
    return sorted(candidates,key=lambda x:x['score'],reverse=True)[:5]
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('index');p.add_argument('--port',type=int,default=8091);a=p.parse_args()
    rows=json.load(open(a.index));records={}
    for r in rows:records.setdefault(norm(r['number']),[]).append(r)
    class Handler(BaseHTTPRequestHandler):
        def do_GET(self):
            q=parse_qs(urlparse(self.path).query)
            result=lookup(records,*(q.get(k,[''])[0] for k in ('street','number','city')))
            body=json.dumps(result,ensure_ascii=False).encode();self.send_response(200);self.send_header('Content-Type','application/json');self.end_headers();self.wfile.write(body)
        def log_message(self,*args):pass
    HTTPServer(('127.0.0.1',a.port),Handler).serve_forever()
