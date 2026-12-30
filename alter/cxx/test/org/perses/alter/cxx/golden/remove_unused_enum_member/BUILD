load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_unused_enum_member",
    golden_file = "remove_unused_enum_member.golden",
    input_files = ["remove_unused_enum_member.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedEnumMemberTransformation",
)

alter_transformation_golden_test(
    name = "remove_unused_enum_member_all_used",
    golden_file = "remove_unused_enum_member_all_used.golden",
    input_files = ["remove_unused_enum_member_all_used.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedEnumMemberTransformation",
)
