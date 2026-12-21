#!/usr/bin/env bash

set -o nounset
set -o pipefail

# Every statement must survive and the program must still be valid C, so only redundant delimiter
# pairs can go.
for keyword in for while if "-=" return; do
  grep -q -- "${keyword}" t.c || exit 1
done
gcc -fsyntax-only -Werror t.c &> /dev/null || exit 1
exit 0
