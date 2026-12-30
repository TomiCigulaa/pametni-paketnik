"""Build a local geocoding index from an OSM extract (ODbL)."""
import json, sys, osmium
class Addresses(osmium.SimpleHandler):
    def __init__(self):
        super().__init__(); self.records=[]
    def add(self,obj,lon,lat):
        if 'addr:housenumber' not in obj.tags:return
        tags=dict(obj.tags)
        if 'addr:housenumber' in tags and ('addr:street' in tags or 'addr:place' in tags):
            self.records.append(dict(osm_id=obj.id,street=tags.get('addr:street',tags.get('addr:place','')),number=tags['addr:housenumber'],city=tags.get('addr:city',''),postcode=tags.get('addr:postcode',''),lon=lon,lat=lat))
    def node(self,n):
        if n.location.valid(): self.add(n,n.location.lon,n.location.lat)
    def way(self,w):
        if 'addr:housenumber' not in w.tags:return
        points=[n.location for n in w.nodes if n.location.valid()]
        if points:self.add(w,sum(p.lon for p in points)/len(points),sum(p.lat for p in points)/len(points))
a=Addresses()
for obj in osmium.FileProcessor(sys.argv[1]).with_locations().with_filter(osmium.filter.KeyFilter('addr:housenumber')):
    if isinstance(obj,osmium.osm.Node): a.node(obj)
    elif isinstance(obj,osmium.osm.Way): a.way(obj)
with open(sys.argv[2],'w') as f:json.dump(a.records,f,ensure_ascii=False)
print('Indexed addresses',len(a.records))
