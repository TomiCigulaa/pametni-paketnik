import osmium,json,sys
points=[]
for o in osmium.FileProcessor(sys.argv[1]).with_locations().with_filter(osmium.filter.TagFilter(('amenity','post_office'),('amenity','parcel_locker'))):
    if isinstance(o,osmium.osm.Node) and o.location.valid():lat,lon=o.location.lat,o.location.lon
    elif isinstance(o,osmium.osm.Way):
        p=[n.location for n in o.nodes if n.location.valid()]
        if not p:continue
        lat=sum(x.lat for x in p)/len(p);lon=sum(x.lon for x in p)/len(p)
    else:continue
    points.append(dict(osm_id=o.id,type='node' if isinstance(o,osmium.osm.Node) else 'way',lat=lat,lon=lon,tags=dict(o.tags)))
json.dump(points,open(sys.argv[2],'w'),ensure_ascii=False)
print(len(points))
