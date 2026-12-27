load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "unwrap_loop",
    golden_file = "unwrap_loop.golden",
    input_files = ["unwrap_loop.c"],
    transformation = "org.perses.astra.cxx.UnwrapLoopTransformation",
)

astra_transformation_golden_test(
    name = "unwrap_loop_none",
    golden_file = "unwrap_loop_none.golden",
    input_files = ["unwrap_loop_none.c"],
    transformation = "org.perses.astra.cxx.UnwrapLoopTransformation",
)
