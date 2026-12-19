#!/usr/bin/env bash
# ============================================================
#  L-systems exercise: batch grader.  See README.md.
#
#    ./grade.sh [--sandbox] SUBMISSION [OUTPUT_DIR]
#    ./grade.sh --batch [-j JOBS] [--no-sandbox] SUBMISSIONS_DIR [OUTPUT_DIR]
#
#  By default, grades one submission (a .hs file, a .zip, or a
#  directory) and prints its report, with each failing check in full.
#
#  With --batch, each entry directly inside SUBMISSIONS_DIR is one
#  submission.  Results go to OUTPUT_DIR (default ./grading-results):
#  summary.md, summary.tsv, and one folder per submission with
#  report.txt and the raw logs.  See README.md.
# ============================================================

set -uo pipefail

HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SELF="$HERE/$(basename "${BASH_SOURCE[0]}")"
# Reference solution: LSystemSolutions.hs next to this script (the
# layout handed to students), else ../solution/LSystem.hs.
if [[ -z "${REF_SOLUTION:-}" ]]; then
  if [[ -f "$HERE/LSystemSolutions.hs" ]]; then REF_SOLUTION="$HERE/LSystemSolutions.hs"
  else REF_SOLUTION="$HERE/../solution/LSystem.hs"; fi
fi
: "${GHC:=ghc}"
: "${RUN_LIMIT:=600}"       # seconds for the whole test run of one submission
: "${COMPILE_LIMIT:=300}"   # seconds for compiling one submission
: "${MEMORY_LIMIT:=1g}"     # heap limit for one test run
export REF_SOLUTION GHC RUN_LIMIT COMPILE_LIMIT MEMORY_LIMIT

usage() {
  cat >&2 <<EOF
usage: $0 [--sandbox] SUBMISSION [OUTPUT_DIR]
       $0 --batch [-j JOBS] [--no-sandbox] SUBMISSIONS_DIR [OUTPUT_DIR]

Without --batch: grade SUBMISSION (an LSystem.hs under any name, a .zip,
or a directory) and print its report, with each failing check in full.
The work files are deleted afterwards unless OUTPUT_DIR is given.

  --batch        grade every entry directly inside SUBMISSIONS_DIR (each
                 a .hs file, a .zip, or a directory) and write a summary
  -j JOBS        with --batch: grade this many in parallel (default 1)
  --sandbox      run student code in a bubblewrap sandbox (needs bwrap);
                 the default with --batch
  --no-sandbox   run student code without isolation; the default
                 without --batch
EOF
  exit 2
}

# ------------------------------------------------------------
# Run a command, sandboxed if requested: read-only file system except
# the submission's own work folder, private /tmp, no network.
# ------------------------------------------------------------
sb() {
  local work="$1"; shift
  if [[ "$SANDBOX" == yes ]]; then
    bwrap --ro-bind / / --dev /dev --proc /proc --tmpfs /tmp \
          --bind "$work" "$work" --chdir "$work" \
          --unshare-all --die-with-parent --new-session -- "$@"
  else
    ( cd "$work" && "$@" )
  fi
}

# ------------------------------------------------------------
# Grade one submission.  Writes $out/submissions/<id>/{report.txt,
# summary.row, ...}.  Arguments: output dir, entry.
# ------------------------------------------------------------
grade_one() {
  local out="$1" entry="$2"
  local base id work src="" ext="" root=""
  local -a notes=()
  base="$(basename "$entry")"
  id="$base"; id="${id%.hs}"; id="${id%.zip}"
  work="$out/submissions/$id"
  rm -rf "$work"; mkdir -p "$work/src"

  row() {  # status compile p1 p2 p3 p4 gallery extensions failing
    local n="" x
    for x in "${notes[@]}"; do n="${n:+$n; }$x"; done
    n="${n//$'\t'/ }"
    printf '%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\t%s\n' \
      "$1" "$id" "$2" "$3" "$4" "$5" "$6" "$7" "$8" "$9" "${n:--}" > "$work/summary.row"
    [[ -f "$work/report.txt" ]] || write_report "$work" "$id" "$1" "$8" "${notes[@]}"
    echo "[$1] $id" >&2
  }

  # ---- find the LSystem.hs (and Extensions.hs, if any) ----
  shopt -s nocasematch
  if [[ -d "$entry" ]]; then
    root="$entry"
  elif [[ -f "$entry" && "$base" == *.zip ]]; then
    mkdir -p "$work/unpacked"
    if ! unzip -q -o "$entry" -d "$work/unpacked" >/dev/null 2>&1; then
      notes+=("could not unzip")
      row BROKEN - - - - - - - -; shopt -u nocasematch; return
    fi
    root="$work/unpacked"
  elif [[ -f "$entry" && "$base" == *.hs ]]; then
    if [[ "$base" =~ (^|[_.-])(extensions|main)(-[0-9]+)?\.hs$ ]]; then
      notes+=("looks like a Main.hs/Extensions.hs, not an LSystem.hs: put it in a folder with its LSystem.hs")
      row SKIPPED - - - - - - - -; shopt -u nocasematch; return
    fi
    src="$entry"
  else
    notes+=("not a .hs file, .zip or directory")
    row SKIPPED - - - - - - - -; shopt -u nocasematch; return
  fi
  shopt -u nocasematch

  if [[ -n "$root" ]]; then
    local -a cands=()
    mapfile -t cands < <(find "$root" -type f -iname '*lsystem*.hs' ! -path '*__MACOSX*' | sort)
    if (( ${#cands[@]} == 0 )); then
      mapfile -t cands < <(grep -rlE --include='*.hs' '^module[[:space:]]+LSystem\b' "$root" 2>/dev/null \
                           | grep -v __MACOSX | sort)
    fi
    if (( ${#cands[@]} == 0 )); then
      notes+=("no LSystem.hs found")
      row BROKEN - - - - - - - -; return
    fi
    # never mistake the reference solution for the submission
    local c refpath; local -a keep=()
    refpath="$(realpath "$REF_SOLUTION")"
    for c in "${cands[@]}"; do [[ "$(realpath "$c")" == "$refpath" ]] || keep+=("$c"); done
    cands=("${keep[@]}")
    if (( ${#cands[@]} == 0 )); then
      notes+=("no LSystem.hs found")
      row BROKEN - - - - - - - -; return
    fi
    src="${cands[0]}"
    if (( ${#cands[@]} > 1 )); then
      notes+=("${#cands[@]} candidate LSystem files, graded ${src#"$root"/}")
    fi
    ext="$(find "$root" -type f -iname '*extensions*.hs' ! -path '*__MACOSX*' | sort | head -n1)"
  fi
  echo "${src}" > "$work/source.txt"

  # ---- normalise the module header ----
  local f="$work/src/LSystem.hs"
  cp "$src" "$f"
  if grep -qE '^module[[:space:]]+LSystem([[:space:](]|$)' "$f"; then
    if grep -qE '^module[[:space:]]+LSystem[[:space:]]*\(' "$f"; then
      notes+=("module has an export list")
    fi
  elif grep -qE '^module[[:space:]]+' "$f"; then
    local old
    old="$(grep -m1 -oE '^module[[:space:]]+[A-Za-z0-9_.]+' "$f" | awk '{print $2}')"
    sed -i -E '0,/^module[[:space:]]+[A-Za-z0-9_.]+/s//module LSystem/' "$f"
    notes+=("module was called $old; renamed to LSystem")
  else
    awk 'BEGIN{d=0} !d && /^import[[:space:]]/ {print "module LSystem where"; d=1} {print} END{if(!d) print "module LSystem where"}' \
      "$src" > "$f"
    notes+=("no module header; added one")
  fi
  cp "$out/_harness/Grader.hs" "$out/_harness/Ref.hs" "$work/src/"

  # ---- compile (type errors are deferred to run time) ----
  sb "$work" timeout -k 10 "$COMPILE_LIMIT" "$GHC" -package-env - -O0 -fno-omit-yields \
     -fdefer-type-errors -fdefer-out-of-scope-variables -Wall -Wno-missing-signatures \
     -Wno-unused-imports -Wno-name-shadowing -Wno-type-defaults \
     -isrc -outputdir build -rtsopts -o grader src/Grader.hs > "$work/compile.log" 2>&1
  local crc=$?
  local deferred incomplete compile
  deferred=$(grep -cE 'Wdeferred-(type-errors|out-of-scope-variables)' "$work/compile.log")
  incomplete=$(grep -cE 'Wincomplete-(uni-)?patterns' "$work/compile.log")
  (( incomplete > 0 )) && notes+=("$incomplete incomplete-pattern warning(s)")

  # ---- extensions: just check they compile ----
  local extstatus="none"
  if [[ -n "$ext" ]]; then
    mkdir -p "$work/ext"
    cp "$(dirname "$ext")"/*.hs "$work/ext/" 2>/dev/null
    cp "$ext" "$work/ext/Extensions.hs"
    cp "$f" "$work/ext/LSystem.hs"
    if sb "$work" timeout -k 10 "$COMPILE_LIMIT" "$GHC" -package-env - -fno-code -iext \
          ext/Extensions.hs > "$work/extensions.log" 2>&1; then
      extstatus="compiles"
    else
      extstatus="errors"
    fi
  fi

  if (( crc != 0 )); then
    compile="FAILED"
    local first
    first="$(grep -m1 -A3 -E 'error' "$work/compile.log" | tr -s ' \n' ' ' | cut -c1-200)"
    notes+=("compile: $first")
    write_report "$work" "$id" BROKEN "$extstatus" "${notes[@]}"
    row BROKEN "$compile" - - - - - "$extstatus" -
    return
  fi
  if (( deferred > 0 )); then compile="ok ($deferred deferred error(s))"; else compile="ok"; fi

  # ---- run the tests ----
  sb "$work" timeout -k 10 "$RUN_LIMIT" ./grader +RTS "-M$MEMORY_LIMIT" -RTS ${GRADER_ARGS:-} \
     > "$work/results.tsv" 2> "$work/run.stderr"
  local rrc=$?
  local done=no
  grep -q '^DONE' "$work/results.tsv" && done=yes
  if [[ "$done" == no ]]; then
    case $rrc in
      124|137) notes+=("test run killed after ${RUN_LIMIT}s; later tests missing") ;;
      251)     notes+=("test run ran out of memory; later tests missing") ;;
      *)       notes+=("test run died (exit $rrc); later tests missing") ;;
    esac
  fi

  local counts
  counts="$(awk -F'\t' '
    $1 == "RESULT" { t[$2]++; if ($4 == "PASS") p[$2]++;
                     else { f = f (f ? ", " : "") ($2 == "G" ? "gallery " : "") $3 " (" $4 ")"; bad++ } }
    END {
      split("1 2 3 4 G", ps, " ")
      for (i = 1; i <= 5; i++) printf "%d/%d\t", p[ps[i]], t[ps[i]]
      printf "%s\t%d\n", (f ? f : "-"), bad
    }' "$work/results.tsv")"
  local c1 c2 c3 c4 cg failing nbad status
  IFS=$'\t' read -r c1 c2 c3 c4 cg failing nbad <<< "$counts"
  if [[ "$done" == yes && "$nbad" == 0 ]]; then status=GREEN; else status=CHECK; fi

  write_report "$work" "$id" "$status" "$extstatus" "${notes[@]}"
  row "$status" "$compile" "$c1" "$c2" "$c3" "$c4" "$cg" "$extstatus" "$failing"
}

write_report() {
  local work="$1" id="$2" status="$3" extstatus="$4"; shift 4
  {
    echo "Submission:  $id"
    echo "Graded file: $(cat "$work/source.txt" 2>/dev/null)"
    echo "Status:      $status"
    for n in "$@"; do echo "Note:        $n"; done
    echo
    echo "== Compilation (warnings and errors from the submission) =="
    if [[ -s "$work/compile.log" ]]; then
      grep -vE '^\[[ 0-9]+ of [ 0-9]+\]|^Linking ' "$work/compile.log" || true
    fi
    echo
    if [[ -f "$work/results.tsv" ]]; then
      echo "== Tests =="
      # DETAIL lines (from --full) replace the one-line detail
      awk -F'\t' '
        function flush() { if (pend != "" && !nd) printf "           %s\n", pend; pend = "" }
        $1 == "RESULT" {
          flush()
          part = ($2 == "G" ? "gallery" : "part " $2)
          if (nd || (full && $4 != "PASS")) print ""
          printf "%-8s %-10s %s\n", part, $4, $3
          pend = $5; nd = 0
        }
        $1 == "DETAIL" { full = 1; printf "           %s\n", substr($0, 8); nd = 1 }
        END { flush() }' "$work/results.tsv"
      grep -q '^DONE' "$work/results.tsv" || echo "!! the test run did not finish; see run.stderr"
      if [[ -s "$work/run.stderr" ]]; then
        echo
        echo "== Run-time stderr (first 20 lines) =="
        head -n 20 "$work/run.stderr"
      fi
      echo
    fi
    echo "== Extensions.hs: $extstatus =="
    if [[ "$extstatus" == errors ]]; then grep -vE '^\[[ 0-9]+ of' "$work/extensions.log"; fi
  } > "$work/report.txt"
}

# ------------------------------------------------------------
# Internal entry point used by xargs for parallel grading
# ------------------------------------------------------------
if [[ "${1:-}" == --one-internal ]]; then
  SANDBOX="$3"
  grade_one "$2" "$4"
  exit 0
fi

# ------------------------------------------------------------
# Main
# ------------------------------------------------------------
JOBS=1
SANDBOX=
SINGLE=yes
args=()
while (( $# )); do
  case "$1" in
    -j) JOBS="${2:?}"; shift 2 ;;
    -j*) JOBS="${1#-j}"; shift ;;
    --sandbox) SANDBOX=yes; shift ;;
    --no-sandbox) SANDBOX=no; shift ;;
    --batch) SINGLE=no; shift ;;
    --single) SINGLE=yes; shift ;;   # the default; kept for old scripts
    -h|--help) usage ;;
    -*) usage ;;
    *) args+=("$1"); shift ;;
  esac
done
(( ${#args[@]} >= 1 && ${#args[@]} <= 2 )) || usage
SUB="$(realpath "${args[0]}")"
# Batch mode grades other people's code, so sandbox it by default;
# a single run is usually a student checking their own work.
[[ -n "$SANDBOX" ]] || { [[ "$SINGLE" == yes ]] && SANDBOX=no || SANDBOX=yes; }
if [[ "$SINGLE" == yes ]]; then
  [[ -e "$SUB" ]] || { echo "no such file or directory: $SUB" >&2; exit 2; }
else
  [[ -d "$SUB" ]] || { echo "no such directory: $SUB" >&2; exit 2; }
fi
[[ -f "$REF_SOLUTION" ]] || { echo "reference solution not found: $REF_SOLUTION (set REF_SOLUTION)" >&2; exit 2; }
command -v "$GHC" >/dev/null || { echo "ghc not found" >&2; exit 2; }

if [[ "$SANDBOX" == yes ]]; then
  if ! command -v bwrap >/dev/null || ! bwrap --ro-bind / / --unshare-all -- true 2>/dev/null; then
    echo "bubblewrap (bwrap) is not available or not working here." >&2
    echo "Install it, or rerun with --no-sandbox to run student code unisolated." >&2
    exit 2
  fi
fi

setup_harness() {
  mkdir -p "$OUT/_harness" "$OUT/submissions"
  cp "$HERE/Grader.hs" "$OUT/_harness/"
  { echo '{-# OPTIONS_GHC -w #-}'
    sed -E '0,/^module[[:space:]]+[A-Za-z0-9_.]+/s//module Ref/' "$REF_SOLUTION"
  } > "$OUT/_harness/Ref.hs"
}

# ---- single submission: grade it and print the full report ----
if [[ "$SINGLE" == yes ]]; then
  if (( ${#args[@]} == 2 )); then
    OUT="$(realpath -m "${args[1]}")"
  else
    OUT="$(mktemp -d "${TMPDIR:-/tmp}/lsystems-grade.XXXXXX")"
    trap 'rm -rf "$OUT"' EXIT
  fi
  case "$OUT/" in "$SUB"/*) echo "OUTPUT_DIR must not be inside SUBMISSION" >&2; exit 2 ;; esac
  setup_harness
  GRADER_ARGS=--full grade_one "$OUT" "$SUB"
  id="$(basename "$SUB")"; id="${id%.hs}"; id="${id%.zip}"
  echo >&2
  cat "$OUT/submissions/$id/report.txt"
  (( ${#args[@]} == 2 )) && echo >&2 && echo "Work files: $OUT/submissions/$id" >&2
  grep -q '^GREEN' "$OUT/submissions/$id/summary.row"
  exit $?
fi

OUT="$(realpath -m "${args[1]:-grading-results}")"
case "$OUT/" in "$SUB"/*) echo "OUTPUT_DIR must not be inside SUBMISSIONS_DIR" >&2; exit 2 ;; esac
setup_harness

# Self-test: the reference solution must come out GREEN.
echo "Self-test: grading the reference solution..." >&2
SELFTEST="$OUT/_selftest"
rm -rf "$SELFTEST"; mkdir -p "$SELFTEST/_harness"
cp "$OUT/_harness/"*.hs "$SELFTEST/_harness/"
cp "$REF_SOLUTION" "$SELFTEST/reference.hs"
grade_one "$SELFTEST" "$SELFTEST/reference.hs" 2>/dev/null
if ! grep -q '^GREEN' "$SELFTEST/submissions/reference/summary.row"; then
  echo "Self-test FAILED: see $SELFTEST/submissions/reference/report.txt" >&2
  exit 1
fi
echo "Self-test ok." >&2

mapfile -d '' entries < <(find "$SUB" -mindepth 1 -maxdepth 1 ! -name '.*' -print0 | sort -z)
echo "Grading ${#entries[@]} submission(s) from $SUB" >&2
if (( ${#entries[@]} > 0 )); then
  printf '%s\0' "${entries[@]}" | xargs -0 -n1 -P "$JOBS" "$SELF" --one-internal "$OUT" "$SANDBOX"
fi

# ---- summary ----
header=$'status\tsubmission\tcompile\tpart1\tpart2\tpart3\tpart4\tgallery\textensions\tfailing tests\tnotes'
rows="$(cat "$OUT"/submissions/*/summary.row 2>/dev/null \
        | awk -F'\t' 'BEGIN{o["BROKEN"]=1;o["CHECK"]=2;o["SKIPPED"]=3;o["GREEN"]=4}
                      {print o[$1] "\t" $0}' | sort -t$'\t' -k1,1n -k3,3 | cut -f2-)"
{ echo "$header"; [[ -n "$rows" ]] && echo "$rows"; } > "$OUT/summary.tsv"
{
  echo "# L-systems grading summary"
  echo
  echo "Generated $(date '+%Y-%m-%d %H:%M') from \`$SUB\`."
  echo
  for s in GREEN CHECK BROKEN SKIPPED; do
    printf -- '- **%s**: %s\n' "$s" "$(grep -c "^$s"$'\t' <<< "$rows")"
  done
  echo
  echo "| status | submission | compile | P1 | P2 | P3 | P4 | gallery | extensions | failing tests | notes |"
  echo "|---|---|---|---|---|---|---|---|---|---|---|"
  [[ -n "$rows" ]] && sed -e 's/|/\\|/g' -e 's/\t/ | /g' -e 's/^/| /' -e 's/$/ |/' <<< "$rows"
  echo
  echo "Per-submission details: \`submissions/<name>/report.txt\`."
} > "$OUT/summary.md"

echo >&2
for s in GREEN CHECK BROKEN SKIPPED; do
  printf '%-8s %s\n' "$s" "$(grep -c "^$s"$'\t' <<< "$rows")" >&2
done
echo "Summary: $OUT/summary.md" >&2
