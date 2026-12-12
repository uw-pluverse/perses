#!/usr/bin/env bash
# Interestingness: the program must still compile *and link*. This keeps reduced variants valid C,
# so the golden is a readable program reflecting the reducer's transformations. Requiring a link
# (not just a compile) keeps main defined -- so its body survives and the in-body transformations
# stay visible -- while a helper made uncalled by callexpr-to-value can still have its body dropped
# by replace-function-def-with-decl.
set -o nounset
gcc -w prog.c -o tmp 2>/dev/null
