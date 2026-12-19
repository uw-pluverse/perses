#!/usr/bin/env bash
#
# Compiles one Rattle file without proofs, as kitten's program under test. Kitten passes the
# program as the last argument, but `rattle build` takes it inside `NAME=ROOT,DEPENDENCY...` and
# needs the interfaces of the standard library, so this script builds the command.
#
# RATTLE_ROOT is the rattle/ folder of a checkout of https://github.com/anthropics/rattle in which
# the compiler is bootstrapped (build/rattle) and the library is built:
#   bazel build --output_groups=code //library/{core,os,access,heap,global,alloc,std}

set -o nounset

readonly RATTLE="${RATTLE_ROOT:?set RATTLE_ROOT to the rattle/ folder of a Rattle checkout}/build/rattle"

if [[ "$#" == 1 && "$1" == "--version" ]]; then
  echo "rattle $(git -C "${RATTLE_ROOT}" rev-parse HEAD)"
  exit 0
fi

if [[ "$#" == 0 ]]; then
  echo "Usage: $0 [RATTLE-FLAG]... FILE.rt"
  exit 1
fi

readonly SOURCE="${@: -1}"
readonly FLAGS=("${@:1:$#-1}")
readonly LIBRARY_CRATES=(core os access heap global alloc std)

OUTPUT_DIR="$(mktemp -d)"
readonly OUTPUT_DIR
trap 'rm -rf "${OUTPUT_DIR}"' EXIT

interfaces=()
for crate in "${LIBRARY_CRATES[@]}"; do
  interfaces+=("${crate}=${RATTLE_ROOT}/bazel-bin/library/${crate}/${crate}.rti")
done

# Not `exec`, so that the trap removes the output; the exit code is kept, since kitten reads
# crashes from it.
"${RATTLE}" build --unproved --crate-name fuzzed --output "${OUTPUT_DIR}/fuzzed" \
  --library-crates "$(IFS=,; echo "${LIBRARY_CRATES[*]}")" \
  "${FLAGS[@]}" "${interfaces[@]}" "fuzzed=${SOURCE},core,std"
