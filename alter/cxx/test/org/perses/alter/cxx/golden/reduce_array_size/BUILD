load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "reduce_array_size",
    golden_file = "reduce_array_size.golden",
    input_files = ["reduce_array_size.c"],
    transformation = "org.perses.alter.cxx.ReduceArraySizeTransformation",
)

alter_transformation_golden_test(
    name = "reduce_array_size_none",
    golden_file = "reduce_array_size_none.golden",
    input_files = ["reduce_array_size_none.c"],
    transformation = "org.perses.alter.cxx.ReduceArraySizeTransformation",
)
