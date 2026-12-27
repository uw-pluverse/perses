load("//test:test.bzl", "reduction_golden_test", "sanity_test")

package(default_visibility = ["//test/org/perses:__subpackages__"])

sanity_test(
    name = "sanity_test",
    source_files = ["hello.smt2"],
    test_script = "r.sh",
)

reduction_golden_test(
    name = "reduction_golden_test",
    enable_edit_caching = True,
    enable_query_caching = True,
    enable_token_reducer = True,
    golden_reduced_file = "golden.smt2",
    reduction_algorithm = "node_priority",
    source_file = "hello.smt2",
    statistics_file = "statistics.txt",
    test_script = "r.sh",
)

reduction_golden_test(
    # With auto, the execution plan must not contain the token pattern reducer.
    name = "auto_token_pattern_reducer_golden_test",
    enable_edit_caching = True,
    enable_query_caching = True,
    golden_progress_file = "golden_auto_token_pattern_reducer_progress.txt",
    golden_reduced_file = "golden.smt2",
    other_flags = {
        "--enable-token-pattern-reducer": "auto",
    },
    perses_bin = "//src/org/perses:perses",
    progress_dump_file = "auto_token_pattern_reducer_progress.txt",
    reduction_algorithm = "node_priority",
    source_file = "hello.smt2",
    test_script = "r.sh",
)

reduction_golden_test(
    # The execution plan must contain the token pattern reducer, as it is asked for.
    name = "token_pattern_reducer_golden_test",
    enable_edit_caching = True,
    enable_query_caching = True,
    golden_progress_file = "golden_token_pattern_reducer_progress.txt",
    golden_reduced_file = "golden_token_pattern_reducer.smt2",
    other_flags = {
        "--enable-token-pattern-reducer": "true",
    },
    perses_bin = "//src/org/perses:perses",
    progress_dump_file = "token_pattern_reducer_progress.txt",
    reduction_algorithm = "node_priority",
    source_file = "hello.smt2",
    test_script = "r.sh",
)

reduction_golden_test(
    name = "vulcan_reduction_golden_test",
    enable_edit_caching = True,
    enable_query_caching = True,
    enable_token_reducer = True,
    enable_vulcan = True,
    golden_reduced_file = "vulcan_golden.smt2",
    reduction_algorithm = "node_priority",
    source_file = "hello.smt2",
    test_script = "r.sh",
)
