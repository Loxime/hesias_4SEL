#!/usr/bin/env bash
set -euo pipefail

output=$1
started=$2
finished=$3
report=$(find gatling/target/gatling -mindepth 2 -maxdepth 2 -name index.html -print 2>/dev/null | sort | tail -1 || true)
mkdir -p "$(dirname "$output")"

description="Le rapport Gatling n'a pas été produit ou ses mesures sont indisponibles."
valid=false
steps='[]'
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
    p95_limit=${GATLING_MAX_P95_MS:-5000}
    if [[ ! "$p95_limit" =~ ^[1-9][0-9]*$ ]]; then
      echo "::error::GATLING_MAX_P95_MS doit être un entier strictement positif."
      exit 1
    fi
    steps=$(jq -n --argjson limit "$p95_limit" --args '
      ($ARGS.positional | map(tonumber)) as $m |
      def step($name; $status): {name:$name, status:$status, stage:"finished"};
      [step("Requêtes : \($m[0]) au total, \($m[1]) réussies"; "passed"),
       step("Requêtes échouées : \($m[2]) (limite : 0)"; if $m[2] == 0 then "passed" else "failed" end),
       step("Débit : \($m[4]) requêtes/s"; "passed"),
       step("Temps de réponse en ms : moyenne \($m[11]), médiane \($m[6]), p99 \($m[9]), maximum \($m[10])"; "passed"),
       step("p95 : \($m[8]) ms (limite : \($limit) ms)"; if $m[8] <= $limit then "passed" else "failed" end)]
    ' "${values[@]}")
    valid=true
  fi
fi

jq -n --arg description "$description" --argjson start "$started" --argjson stop "$finished" --argjson steps "$steps" \
  '{uuid:"gatling-catalog", historyId:"gatling-catalog", name:"Gatling : consultation du catalogue",
    fullName:"gatling.CatalogSimulation", stage:"finished", description:$description,
    start:$start, stop:$stop, steps:$steps, labels:[{name:"suite",value:"Performance"},{name:"framework",value:"Gatling"}]}' > "$output"

if [[ "$valid" != true ]]; then
  echo "::error::Rapport Gatling absent ou mesures illisibles."
  exit 1
fi
