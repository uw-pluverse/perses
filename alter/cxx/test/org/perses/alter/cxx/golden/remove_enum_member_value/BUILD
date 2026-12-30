load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_enum_member_value",
    golden_file = "remove_enum_member_value.golden",
    input_files = ["remove_enum_member_value.c"],
    transformation = "org.perses.alter.cxx.RemoveEnumMemberValueTransformation",
)

alter_transformation_golden_test(
    name = "remove_enum_member_value_no_value",
    golden_file = "remove_enum_member_value_no_value.golden",
    input_files = ["remove_enum_member_value_no_value.c"],
    transformation = "org.perses.alter.cxx.RemoveEnumMemberValueTransformation",
)
