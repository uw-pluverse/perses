#!/usr/bin/env bash

set -o nounset

gcc -o tmp agentic_coded_transformation_aggregate.c

output=$(./tmp; echo $?)

# main returns the first member of s, which is 1.
if [[ "$output" == "1" ]]; then
  exit 0
else
  exit 1
fi
