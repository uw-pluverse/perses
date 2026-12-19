#!/usr/bin/env bash

set -o pipefail
set -o nounset

readonly FILE="hello.rt"

grep "requires" "${FILE}" > /dev/null &&
  grep "length" "${FILE}" > /dev/null &&
  grep "world" "${FILE}" > /dev/null
