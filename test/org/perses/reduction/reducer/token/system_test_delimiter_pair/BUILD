load("//test:test.bzl", "reduction_golden_test")

# The delimiter pair reducer alone, so the golden shows only the pairs it deleted: the program keeps
# every other token.
reduction_golden_test(
    name = "delimiter_pair_reduction_golden_test",
    enable_edit_caching = False,
    enable_query_caching = False,
    golden_reduced_file = "golden_reduced_t.c",
    other_flags = {
        "--enable-latra": "false",
    },
    perses_bin = "//src/org/perses:perses",
    reduction_algorithm = "delimiter_pair",
    source_file = "t.c",
    test_script = "r.sh",
)
