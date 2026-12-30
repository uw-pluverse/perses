load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_unused_struct_field",
    golden_file = "remove_unused_struct_field.golden",
    input_files = ["remove_unused_struct_field.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedStructFieldTransformation",
)

alter_transformation_golden_test(
    name = "remove_unused_struct_field_none",
    golden_file = "remove_unused_struct_field_none.golden",
    input_files = ["remove_unused_struct_field_none.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedStructFieldTransformation",
)
