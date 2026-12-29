#!/usr/bin/env bash
set -euo pipefail

cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

for file in backend/.env frontend/.env; do
    if [[ ! -f "$file" ]]; then
        echo "Manjka $file. Kopiraj $file.example v $file in uredi nastavitve." >&2
        exit 1
    fi
done

if [[ ! -f ../ORV/model/face_embedding_model_dim128.keras ]]; then
    echo "Manjka model: ORV/model/face_embedding_model_dim128.keras" >&2
    exit 1
fi

command -v curl >/dev/null || { echo "Za preverjanje storitev namesti curl." >&2; exit 1; }
if docker compose version >/dev/null 2>&1; then
    compose=(docker compose)
elif command -v docker-compose >/dev/null 2>&1; then
    compose=(docker-compose)
else
    echo "Namesti Docker Compose." >&2
    exit 1
fi
compose+=(--env-file backend/.env --env-file frontend/.env)

"${compose[@]}" config --quiet
if ! docker info >/dev/null 2>&1; then
    echo "Docker ni dosegljiv. Zaženi Docker Desktop in počakaj, da je pripravljen." >&2
    exit 1
fi

echo "Gradnja in zagon vsebnikov..."
"${compose[@]}" up -d --build

wait_for_service() {
    local name="$1" url="$2" service="$3"
    local deadline=$((SECONDS + 120))
    echo "Čakam na $name..."
    while (( SECONDS < deadline )); do
        if curl --fail --silent --output /dev/null --connect-timeout 2 --max-time 5 "$url"; then
            echo "$name je dosegljiv."
            return 0
        fi
        sleep 2
    done
    echo "$name se ni odzval v predvidenem času." >&2
    echo "Preveri: docker compose --env-file backend/.env --env-file frontend/.env logs --tail=100 $service" >&2
    return 1
}

wait_for_service "API za obraze" "http://localhost:5000/health" face_recognition
wait_for_service "Backend API" "http://localhost:3000/" backend
wait_for_service "Spletna aplikacija" "http://localhost:8080/" frontend

printf '\nSpletna aplikacija: http://localhost:8080\nBackend: http://localhost:3000\nAPI za obraze: http://localhost:5000\n'
echo "MongoDB: $("${compose[@]}" port mongo_db 27017)"
echo "Ustavitev (iz mape RAIN): docker compose --env-file backend/.env --env-file frontend/.env down"
