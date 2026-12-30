#!/usr/bin/env bash
set -o nounset

gcc -Werror=implicit-int -c identifier_replacer_prog.c -o /dev/null &> /dev/null || exit 1
[[ "$(grep --only-matching '++' identifier_replacer_prog.c | wc -l)" -eq 2 ]]
