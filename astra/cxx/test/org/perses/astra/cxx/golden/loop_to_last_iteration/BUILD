load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "loop_to_last_iteration",
    golden_file = "loop_to_last_iteration.golden",
    input_files = ["loop_to_last_iteration.c"],
    transformation = "org.perses.astra.cxx.LoopToLastIterationTransformation",
)

astra_transformation_golden_test(
    name = "loop_to_last_iteration_none",
    golden_file = "loop_to_last_iteration_none.golden",
    input_files = ["loop_to_last_iteration_none.c"],
    transformation = "org.perses.astra.cxx.LoopToLastIterationTransformation",
)
