load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "empty_struct_to_int",
    golden_file = "empty_struct_to_int.golden",
    input_files = ["empty_struct_to_int.c"],
    transformation = "org.perses.alter.cxx.EmptyStructToIntTransformation",
)

alter_transformation_golden_test(
    name = "empty_struct_to_int_none",
    golden_file = "empty_struct_to_int_none.golden",
    input_files = ["empty_struct_to_int_none.c"],
    transformation = "org.perses.alter.cxx.EmptyStructToIntTransformation",
)
