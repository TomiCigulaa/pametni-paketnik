#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
mkdir -p UEA/local
python3 -m venv UEA/local/python
UEA/local/python/bin/pip install -r UEA/tools/requirements.txt
for item in 'NASLOVI_HS:addresses' 'ULICE:streets' 'NASELJA:settlements'; do
  source_name=${item%%:*};target_name=${item##*:}
  curl -fL "https://raw.githubusercontent.com/stefanb/gurs-rpe/master/data/$source_name.csv" -o "UEA/local/gurs-$target_name.csv"
done
python3 UEA/tools/import_gurs.py
UEA/local/python/bin/python UEA/tools/geocoder.py UEA/local/gurs-index.json --port 8092 &
geocoder_pid=$!
trap 'kill "$geocoder_pid"' EXIT
for attempt in $(seq 1 30); do
  if curl -sf 'http://127.0.0.1:8092/search?street=&number=&city=' -o /dev/null; then break; fi
  sleep 1
done
GEOCODER_URL=http://127.0.0.1:8092 python3 UEA/tools/geocode_locations.py
python3 UEA/tools/approve_geocoding.py
curl -fL https://download.geofabrik.de/europe/slovenia-latest.osm.pbf -o UEA/local/slovenia.osm.pbf
bash UEA/tools/prepare_osrm.sh
docker compose -f UEA/compose.yaml up -d
python3 UEA/tools/build_routes.py
python3 UEA/tools/verify_data.py
