#!/usr/bin/env bash
# Interestingness for the default-pipeline astra test: a delta_1-style compiler-based property, made
# value-dependent on purpose.
#
# The reduced program must (a) compile under gcc -Wall -Wextra and clang -Weverything without the
# warnings that signal a degenerate/ill-typed program, and (b) when run print EXACTLY "42".
#
# Compiling clean keeps the printf declaration and well-typed code, and requiring the exact output
# "42" forces the value flow that produces 42 to survive -- the deletion-based tree reducer cannot
# drop the printf argument or the variables feeding it (doing so changes the output or breaks
# compilation). What it leaves is `int base = 42; int copy = base; printf("%d\n", copy);`, which the
# tree reducer cannot simplify further (it only deletes). astra's copy-propagation then rewrites the
# copy chain so the now-dead declarations become deletable -- i.e. astra is REQUIRED to make further
# progress, which is exactly what this test demonstrates for the default pipeline.
set -o nounset

rm -f a.out compile.txt out.txt &> /dev/null

if ! gcc -Wall -Wextra default_main_prog.c -o a.out 2> compile.txt; then
  exit 1
fi
if ! clang -Weverything default_main_prog.c -o /dev/null 2>> compile.txt; then
  exit 1
fi

if grep -q "Wimplicit-int" compile.txt \
  || grep -q "Wimplicit-function-declaration" compile.txt \
  || grep -q "Wmain-return-type" compile.txt \
  || grep -q "defaulting to type" compile.txt \
  || grep -q "Wincompatible-library-redeclaration" compile.txt \
  || grep -q "too few arguments" compile.txt; then
  exit 1
fi

./a.out > out.txt
[ "$(cat out.txt)" = "42" ] && exit 0
exit 1
