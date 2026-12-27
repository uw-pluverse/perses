load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_enum_member_value",
    golden_file = "remove_enum_member_value.golden",
    input_files = ["remove_enum_member_value.c"],
    transformation = "org.perses.astra.cxx.RemoveEnumMemberValueTransformation",
)

astra_transformation_golden_test(
    name = "remove_enum_member_value_no_value",
    golden_file = "remove_enum_member_value_no_value.golden",
    input_files = ["remove_enum_member_value_no_value.c"],
    transformation = "org.perses.astra.cxx.RemoveEnumMemberValueTransformation",
)
