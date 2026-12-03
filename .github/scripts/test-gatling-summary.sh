#!/usr/bin/env bash
set -euo pipefail

script_dir=$(cd "$(dirname "$0")" && pwd)
test_dir=$(mktemp -d)
cd "$test_dir"
mkdir -p gatling/target/gatling/run
cat > gatling/target/gatling/run/index.html <<'HTML'
<tbody><tr id="ROOT" >
<td class="value total col-2">35</td>
<td class="value ok col-3">34</td>
<td class="value ko col-4">1</td>
<td class="value ko col-5">2.86</td>
<td class="value total col-6">2.69</td>
<td class="value total col-7">6</td>
<td class="value total col-8">31</td>
<td class="value total col-9">64</td>
<td class="value total col-10">285</td>
<td class="value total col-11">295</td>
<td class="value total col-12">300</td>
<td class="value total col-13">58</td>
<td class="value total col-14">76</td>
</tr></tbody>
HTML
bash "$script_dir/gatling-summary.sh" result.json 1000 2000
jq -e '.start == 1000 and .stop == 2000 and (.description | contains("échouées : 1")) and (.description | contains("p95 285 ms"))' result.json >/dev/null

mkdir empty
cd empty
if bash "$script_dir/gatling-summary.sh" missing.json 1000 2000 >/dev/null; then
  echo "A missing report must fail the summary step" >&2
  exit 1
fi
jq -e '.description | contains("indisponibles")' missing.json >/dev/null
