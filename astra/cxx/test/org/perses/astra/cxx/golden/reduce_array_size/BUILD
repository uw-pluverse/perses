load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "reduce_array_size",
    golden_file = "reduce_array_size.golden",
    input_files = ["reduce_array_size.c"],
    transformation = "org.perses.astra.cxx.ReduceArraySizeTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_size_none",
    golden_file = "reduce_array_size_none.golden",
    input_files = ["reduce_array_size_none.c"],
    transformation = "org.perses.astra.cxx.ReduceArraySizeTransformation",
)
