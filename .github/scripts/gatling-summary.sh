#!/usr/bin/env bash
set -euo pipefail

output=$1
started=$2
finished=$3
report=$(find gatling/target/gatling -mindepth 2 -maxdepth 2 -name index.html -print 2>/dev/null | sort | tail -1 || true)
mkdir -p "$(dirname "$output")"

description="Le rapport Gatling n'a pas été produit ou ses mesures sont indisponibles."
valid=false
if [[ -n "$report" ]]; then
  metrics=$(awk '
    /<tbody><tr id="ROOT"/ { in_root=1; next }
    in_root && /<\/tr>/ { exit }
    in_root && /<td class="value/ {
      value=$0; sub(/^[^>]*>/, "", value); sub(/<.*/, "", value)
      if (value !~ /^[0-9]+([.][0-9]+)?$/) exit 1
      printf "%s%s", separator, value; separator=" "
    }
  ' "$report") || metrics=""
  read -r -a values <<< "$metrics"
  if [[ ${#values[@]} -eq 13 ]]; then
    description="Requêtes : ${values[0]} ; réussies : ${values[1]} ; échouées : ${values[2]} ; débit : ${values[4]} req/s. Temps de réponse : moyenne ${values[11]} ms, médiane ${values[6]} ms, p95 ${values[8]} ms, p99 ${values[9]} ms, maximum ${values[10]} ms. La durée inclut le démarrage des services."
    valid=true
  fi
fi

jq -n --arg description "$description" --argjson start "$started" --argjson stop "$finished" \
  '{uuid:"gatling-catalog", historyId:"gatling-catalog", name:"Gatling : consultation du catalogue",
    fullName:"gatling.CatalogSimulation", stage:"finished", description:$description,
    start:$start, stop:$stop, labels:[{name:"suite",value:"Performance"},{name:"framework",value:"Gatling"}]}' > "$output"

if [[ "$valid" != true ]]; then
  echo "::error::Rapport Gatling absent ou mesures illisibles."
  exit 1
fi
