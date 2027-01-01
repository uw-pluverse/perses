#!/usr/bin/env bash
set -o nounset
gcc -Werror=implicit-int -c finishing_reducer_prog.c -o /dev/null &> /dev/null || exit 1
tr -d '[:space:]' < finishing_reducer_prog.c | grep --quiet 'main().*=7;.*--'
