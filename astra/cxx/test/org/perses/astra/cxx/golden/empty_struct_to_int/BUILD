load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "empty_struct_to_int",
    golden_file = "empty_struct_to_int.golden",
    input_files = ["empty_struct_to_int.c"],
    transformation = "org.perses.astra.cxx.EmptyStructToIntTransformation",
)

astra_transformation_golden_test(
    name = "empty_struct_to_int_none",
    golden_file = "empty_struct_to_int_none.golden",
    input_files = ["empty_struct_to_int_none.c"],
    transformation = "org.perses.astra.cxx.EmptyStructToIntTransformation",
)
