load("//test:test.bzl", "reduction_golden_test", "sanity_test")

package(default_visibility = ["//visibility:public"])

# The seed for astra_enabled_with_default_main_reducer must itself satisfy the property.
sanity_test(
    name = "default_main_prog_sanity_test",
    source_files = ["default_main_prog.c"],
    test_script = "default_main_r.sh",
)

# Integration test for the cxx astra reducer: run a full reduction with the reducer as the main
# algorithm (--alg) on a program that exercises every transformation in the reducer, and golden-
# compare both the reduced result and the reduction progress dump. The progress golden records the
# step-by-step reduction (which transformations fired), so a transformation's behavior is still
# captured even when its effect is subsumed in the final result. Regenerate the goldens with the
# `astra_cxx_reducer_integration_update` and `astra_cxx_reducer_integration_progress_test_update`
# targets, so maintenance is cheap even though the output couples to the whole pipeline.
#
# prog.c is crafted so most transformations actually fire (the progress golden records each). A few
# are invoked but apply no candidate here because an earlier, more aggressive pass consumes their
# opportunities first: simplify-callexpr and replace-callexpr (callexpr-to-value, which runs just
# before both, collapses every call to `0` first, so no call survives for them to rewrite),
# remove-array (aggregate-to-scalar replaces the array-subscript accesses first),
# replace-undefined-function (callexpr-to-value zeroes the calls and remove-unused-function then drops
# the now-unused declarations), simplify-struct-union-decl (aggregate-to-scalar scalarizes the field
# accesses and empty-struct-to-int then rewrites the now-empty struct to int, so no
# definition+variable pair survives to combine), simplify-struct (no nested single-field struct in the
# seed, and aggregate-to-scalar would scalarize one anyway), param-to-local (param-to-global runs first and lifts
# the same parameters), replace-array-access-with-index / reduce-array-size (aggregate-to-scalar
# scalarizes the array accesses first), replace-array-index-var (aggregate-to-scalar scalarizes
# the `local[i]` access in the for-loop before this late pass runs), reduce-array-dim
# (aggregate-to-scalar scalarizes the `grid[1][2]` access before this pass folds the array's
# dimensions), and replace-one-level-typedef-type (TypedefToType, //astra's equivalent of
# replace-simple-typedef, runs first and rewrites every typedef use, so no typedef is left with the
# exactly-one use this pass requires). All still appear in the progress golden as running.
#
# The seed is shaped so the newly scheduled passes fire: `olds(helper())` -- a call through the
# unprototyped `olds`, which the param passes leave alone -- for remove-nested-function, the
# `myint a = s.x` copy for copy-propagation, the non-adjacent prototype/definition of `kept` for
# move-function-body, and the multi-declarator `typedef int ti1, ti2;` (whose declaration TypedefToType
# leaves in place) for replace-simple-typedef.
#
# Only the astra reducer should run: the token reducer (trec) is off by default and latra is disabled
# (--enable-latra false), so the progress dump reflects astra's transformations alone.
# --enable-astra true is what registers astra_cxx_reducer for --alg.
reduction_golden_test(
    name = "astra_cxx_reducer_integration",
    enable_token_reducer = False,
    golden_progress_file = "golden_progress_with_astra_as_main_reducer.txt",
    golden_reduced_file = "golden_reduced_with_astra_as_main_reducer.c",
    other_flags = {
        "--enable-astra": "true",
        "--enable-latra": "false",
    },
    perses_bin = "//astra/cxx/src:perses_cxx",
    progress_dump_file = "progress_with_astra_as_main_reducer.txt",
    # Select astra by its short name (not the FQCN) so this also covers the ReducerFactory short-name
    # registration path wired up by AstraCxxLanguageProfile.extraReducerAnnotations().
    reduction_algorithm = "astra_cxx_reducer",
    source_file = "prog.c",
    test_script = "r.sh",
)

# Companion to the above, but with the DEFAULT main reduction algorithm (no --alg) and, apart from
# --enable-astra true, the default flags. It proves the flag makes astra both run AND matter in perses_cxx:
# AstraCxxLanguageProfile weaves astra_cxx_reducer into the default pipeline (right after the main tree
# reducer), and the value-dependent property in default_main_r.sh (compile-clean + print exactly "42")
# forces a `int base = 42; int copy = base; printf("%d\n", copy);` value flow to survive the
# deletion-based tree reducer -- which only astra's copy-propagation can simplify further. So the
# progress golden shows astra in the plan AND producing accepted variants (non-zero candidates), not
# just running on an already-minimal program. latra is left enabled (its default) so the plan reflects
# the genuine default pipeline. Regenerate the goldens with the
# `astra_enabled_with_default_main_reducer_update` and
# `astra_enabled_with_default_main_reducer_progress_test_update` targets.
reduction_golden_test(
    name = "astra_enabled_with_default_main_reducer",
    golden_progress_file = "golden_progress_with_default_main_reducer.txt",
    golden_reduced_file = "golden_reduced_with_default_main_reducer.c",
    other_flags = {"--enable-astra": "true"},
    perses_bin = "//astra/cxx/src:perses_cxx",
    progress_dump_file = "progress_with_default_main_reducer.txt",
    source_file = "default_main_prog.c",
    test_script = "default_main_r.sh",
)

# The counterpart of astra_enabled_with_default_main_reducer: the same seed and property, but
# without --enable-astra, which is off by default. The progress golden has no astra step in the plan,
# and the reduced golden keeps the `int base = 42;` variable that only astra's copy-propagation
# removes, so the two tests together pin down what the flag switches on. Regenerate the goldens with
# the `astra_disabled_by_default_update` and `astra_disabled_by_default_progress_test_update` targets.
reduction_golden_test(
    name = "astra_disabled_by_default",
    golden_progress_file = "golden_progress_with_astra_disabled.txt",
    golden_reduced_file = "golden_reduced_with_astra_disabled.c",
    perses_bin = "//astra/cxx/src:perses_cxx",
    progress_dump_file = "progress_with_astra_disabled.txt",
    source_file = "default_main_prog.c",
    test_script = "default_main_r.sh",
)
