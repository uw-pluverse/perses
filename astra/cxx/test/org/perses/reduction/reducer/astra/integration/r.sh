#!/usr/bin/env bash
# Interestingness: the program must still compile *and link*. This keeps reduced variants valid C,
# so the golden is a readable program reflecting the reducer's transformations. Requiring a link
# (not just a compile) keeps main defined -- so its body survives and the in-body transformations
# stay visible -- while a helper made uncalled by callexpr-to-value can still have its body dropped
# by replace-function-def-with-decl.
#
# `fp != 0` occurs only in the body of the original main. Without this check,
# promote-function-to-main would replace that main with the tiny `kept`, and most transformations
# would have nothing left to work on. `static` occurs only on `kept`, and is lost if `kept` becomes
# `main` and keeps the statements of the original one, which would leave no function to rename or move.
set -o nounset
grep -q "fp != 0" prog.c && grep -q "static" prog.c && gcc -w prog.c -o tmp 2>/dev/null
