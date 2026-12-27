load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "reduce_pointer_level",
    golden_file = "reduce_pointer_level.golden",
    input_files = ["reduce_pointer_level.c"],
    transformation = "org.perses.astra.cxx.ReducePointerLevelTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_level_none",
    golden_file = "reduce_pointer_level_none.golden",
    input_files = ["reduce_pointer_level_none.c"],
    transformation = "org.perses.astra.cxx.ReducePointerLevelTransformation",
)
