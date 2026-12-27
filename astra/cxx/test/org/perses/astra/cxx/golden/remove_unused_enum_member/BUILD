load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_unused_enum_member",
    golden_file = "remove_unused_enum_member.golden",
    input_files = ["remove_unused_enum_member.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedEnumMemberTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_enum_member_all_used",
    golden_file = "remove_unused_enum_member_all_used.golden",
    input_files = ["remove_unused_enum_member_all_used.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedEnumMemberTransformation",
)
