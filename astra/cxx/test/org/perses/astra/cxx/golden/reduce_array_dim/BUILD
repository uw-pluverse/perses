load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "reduce_array_dim",
    golden_file = "reduce_array_dim.golden",
    input_files = ["reduce_array_dim.c"],
    transformation = "org.perses.astra.cxx.ReduceArrayDimTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_dim_none",
    golden_file = "reduce_array_dim_none.golden",
    input_files = ["reduce_array_dim_none.c"],
    transformation = "org.perses.astra.cxx.ReduceArrayDimTransformation",
)
