load("//test:test.bzl", "reduction_golden_test", "sanity_test")

package(default_visibility = ["//visibility:public"])

# The seed for alter_enabled_with_default_main_reducer must itself satisfy the property.
sanity_test(
    name = "default_main_prog_sanity_test",
    source_files = ["default_main_prog.c"],
    test_script = "default_main_r.sh",
)

# Integration test for the cxx alter reducer: run a full reduction with the reducer as the main
# algorithm (--alg) on a program that exercises every transformation in the reducer, and golden-
# compare both the reduced result and the reduction progress dump. The progress golden records the
# step-by-step reduction (which transformations fired), so a transformation's behavior is still
# captured even when its effect is subsumed in the final result. Regenerate the goldens with the
# `alter_cxx_reducer_integration_update` and `alter_cxx_reducer_integration_progress_test_update`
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
# definition+variable pair survives to combine), simplify-struct (aggregate-to-scalar scalarizes the
# single-field structs first), param-to-local (param-to-global runs first and lifts
# the same parameters), replace-array-access-with-index / reduce-array-size (aggregate-to-scalar
# scalarizes the array accesses first), replace-array-index-var (aggregate-to-scalar scalarizes
# the `local[i]` access in the for-loop before this late pass runs), reduce-array-dim
# (aggregate-to-scalar scalarizes the `grid[1][2]` access before this pass folds the array's
# dimensions), replace-one-level-typedef-type (TypedefToType, //alter's equivalent of
# replace-simple-typedef, runs first and rewrites every typedef use, so no typedef is left with the
# exactly-one use this pass requires), inline-tag-definition (no struct is left with exactly one
# use when it runs), assignment-to-return (no block of a non-void function ends in a store when it
# runs), return-value-to-zero (the seed only returns literals), and count-down-loop
# (loop-to-last-iteration runs first and removes the only loop). All still appear in the progress
# golden as running.
#
# The seed is shaped so the newly scheduled passes fire: `olds(helper())` -- a call through the
# unprototyped `olds`, which the param passes leave alone -- for remove-nested-function, the
# `myint a = s.x` copy for copy-propagation, the non-adjacent prototype/definition of `kept` for
# move-function-body, and the multi-declarator `typedef int ti1, ti2;` (whose declaration TypedefToType
# leaves in place) for replace-simple-typedef.
#
# Only the alter reducer should run: the token reducer (trec) is off by default and latra is disabled
# (--enable-latra false), so the progress dump reflects alter's transformations alone. --alg selects
# alter even with --enable-alter false, which only removes alter from the default pipeline.
reduction_golden_test(
    name = "alter_cxx_reducer_integration",
    enable_token_reducer = False,
    golden_progress_file = "golden_progress_with_alter_as_main_reducer.txt",
    golden_reduced_file = "golden_reduced_with_alter_as_main_reducer.c",
    other_flags = {"--enable-latra": "false"},
    progress_dump_file = "progress_with_alter_as_main_reducer.txt",
    # Select alter by its short name (not the FQCN) so this also covers its registration in
    # ReducerFactory.
    reduction_algorithm = "alter_cxx_reducer",
    source_file = "prog.c",
    test_script = "r.sh",
)

# Companion to the above, but with the DEFAULT main reduction algorithm (no --alg) and, apart from
# --enable-alter true, the default flags. It proves the flag makes alter both run AND matter: the
# ALTER stage runs alter_cxx_reducer right after the main tree reducer, and the value-dependent
# property in default_main_r.sh (compile-clean + print exactly "42") forces a `int base = 42; int copy = base; printf("%d\n", copy);` value flow to survive the
# deletion-based tree reducer -- which only alter's copy-propagation can simplify further. So the
# progress golden shows alter in the plan AND producing accepted variants (non-zero candidates), not
# just running on an already-minimal program. latra is left enabled (its default) so the plan reflects
# the genuine default pipeline. Regenerate the goldens with the
# `alter_enabled_with_default_main_reducer_update` and
# `alter_enabled_with_default_main_reducer_progress_test_update` targets.
reduction_golden_test(
    name = "alter_enabled_with_default_main_reducer",
    golden_progress_file = "golden_progress_with_default_main_reducer.txt",
    golden_reduced_file = "golden_reduced_with_default_main_reducer.c",
    other_flags = {
        # These are the defaults of Perses, which the test macro turns off. The plan in the progress
        # golden shows that the token pattern reducer runs after alter and latra, and that the
        # stages before it are repeated.
        "--enable-alter": "true",
        "--enable-delimiter-pair-reducer": "true",
        "--enable-token-pattern-reducer": "auto",
        "--global-fixpoint": "auto",
    },
    progress_dump_file = "progress_with_default_main_reducer.txt",
    source_file = "default_main_prog.c",
    test_script = "default_main_r.sh",
)

sanity_test(
    name = "identifier_replacer_prog_sanity_test",
    source_files = ["identifier_replacer_prog.c"],
    test_script = "identifier_replacer_r.sh",
)

# The property needs two increments. Only the identifier replacer can make both use the same
# variable, which allows deleting the declaration of the other one.
reduction_golden_test(
    name = "identifier_replacer_enabled",
    golden_reduced_file = "golden_reduced_with_identifier_replacer.c",
    other_flags = {
        "--enable-alter": "true",
        "--enable-identifier-replacer": "true",
    },
    source_file = "identifier_replacer_prog.c",
    test_script = "identifier_replacer_r.sh",
)

# The counterpart of identifier_replacer_enabled with the default of the flag.
reduction_golden_test(
    name = "identifier_replacer_disabled",
    golden_reduced_file = "golden_reduced_without_identifier_replacer.c",
    other_flags = {"--enable-alter": "true"},
    source_file = "identifier_replacer_prog.c",
    test_script = "identifier_replacer_r.sh",
)

# The counterpart of alter_enabled_with_default_main_reducer: the same seed and property, but
# with --enable-alter false. The progress golden has no alter step in the plan,
# and the reduced golden keeps the `int base = 42;` variable that only alter's copy-propagation
# removes, so the two tests together pin down what the flag switches on. Regenerate the goldens with
# the `alter_disabled_update` and `alter_disabled_progress_test_update` targets.
reduction_golden_test(
    name = "alter_disabled",
    golden_progress_file = "golden_progress_with_alter_disabled.txt",
    golden_reduced_file = "golden_reduced_with_alter_disabled.c",
    other_flags = {"--enable-alter": "false"},
    progress_dump_file = "progress_with_alter_disabled.txt",
    source_file = "default_main_prog.c",
    test_script = "default_main_r.sh",
)

sanity_test(
    name = "finishing_reducer_prog_sanity_test",
    source_files = ["finishing_reducer_prog.c"],
    test_script = "finishing_reducer_r.sh",
)

# Runs only the finishing reducer, selected by its short name to cover its registration.
reduction_golden_test(
    name = "alter_cxx_finishing_reducer_integration",
    enable_token_reducer = False,
    golden_reduced_file = "golden_reduced_with_finishing_reducer_as_main_reducer.c",
    other_flags = {"--enable-latra": "false"},
    reduction_algorithm = "alter_cxx_finishing_reducer",
    source_file = "finishing_reducer_prog.c",
    test_script = "finishing_reducer_r.sh",
)

# Nothing else moves the global into main and joins it with its first assignment.
reduction_golden_test(
    name = "finishing_stage_enabled",
    golden_reduced_file = "golden_reduced_with_finishing_stage.c",
    other_flags = {
        "--enable-alter": "true",
        "--enable-finishing-stage": "true",
    },
    source_file = "finishing_reducer_prog.c",
    test_script = "finishing_reducer_r.sh",
)

# The counterpart of finishing_stage_enabled with the default of the flag.
reduction_golden_test(
    name = "finishing_stage_disabled",
    golden_reduced_file = "golden_reduced_without_finishing_stage.c",
    other_flags = {"--enable-alter": "true"},
    source_file = "finishing_reducer_prog.c",
    test_script = "finishing_reducer_r.sh",
)
