load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_unused_struct_field",
    golden_file = "remove_unused_struct_field.golden",
    input_files = ["remove_unused_struct_field.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedStructFieldTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_struct_field_none",
    golden_file = "remove_unused_struct_field_none.golden",
    input_files = ["remove_unused_struct_field_none.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedStructFieldTransformation",
)
