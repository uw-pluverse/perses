load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "count_down_loop",
    golden_file = "count_down_loop.golden",
    input_files = ["count_down_loop.c"],
    transformation = "org.perses.astra.cxx.CountDownLoopTransformation",
)

astra_transformation_golden_test(
    name = "count_down_loop_none",
    golden_file = "count_down_loop_none.golden",
    input_files = ["count_down_loop_none.c"],
    transformation = "org.perses.astra.cxx.CountDownLoopTransformation",
)
