load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "merge_nested_ifs",
    golden_file = "merge_nested_ifs.golden",
    input_files = ["merge_nested_ifs.c"],
    transformation = "org.perses.alter.cxx.MergeNestedIfsTransformation",
)

alter_transformation_golden_test(
    name = "merge_nested_ifs_none",
    golden_file = "merge_nested_ifs_none.golden",
    input_files = ["merge_nested_ifs_none.c"],
    transformation = "org.perses.alter.cxx.MergeNestedIfsTransformation",
)
