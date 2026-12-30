#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
image=ghcr.io/project-osrm/osrm-backend:v5.27.1
mkdir -p local/distance local/duration
for profile in distance duration; do
  cp local/slovenia.osm.pbf "local/$profile/slovenia.osm.pbf"
  docker run --rm "$image" cat /opt/car.lua | sed -E "s/weight_name[[:space:]]+= 'routability'/weight_name = '$profile'/" > "local/$profile/car.lua"
  grep -q "weight_name = '$profile'" "local/$profile/car.lua"
  docker run --rm -v "$PWD/local/$profile:/data" "$image" osrm-extract -t 2 -p /data/car.lua /data/slovenia.osm.pbf
  docker run --rm -v "$PWD/local/$profile:/data" "$image" osrm-contract -t 2 /data/slovenia.osrm
 done
