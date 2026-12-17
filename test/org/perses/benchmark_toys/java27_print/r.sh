#!/usr/bin/env bash

set -o pipefail
set -o nounset

readonly FILE="HelloJava27.java.txt"

grep "world" "${FILE}" > /dev/null
