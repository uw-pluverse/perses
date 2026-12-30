load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "reduce_array_dim",
    golden_file = "reduce_array_dim.golden",
    input_files = ["reduce_array_dim.c"],
    transformation = "org.perses.alter.cxx.ReduceArrayDimTransformation",
)

alter_transformation_golden_test(
    name = "reduce_array_dim_none",
    golden_file = "reduce_array_dim_none.golden",
    input_files = ["reduce_array_dim_none.c"],
    transformation = "org.perses.alter.cxx.ReduceArrayDimTransformation",
)
