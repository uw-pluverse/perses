load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "merge_nested_ifs",
    golden_file = "merge_nested_ifs.golden",
    input_files = ["merge_nested_ifs.c"],
    transformation = "org.perses.astra.cxx.MergeNestedIfsTransformation",
)

astra_transformation_golden_test(
    name = "merge_nested_ifs_none",
    golden_file = "merge_nested_ifs_none.golden",
    input_files = ["merge_nested_ifs_none.c"],
    transformation = "org.perses.astra.cxx.MergeNestedIfsTransformation",
)
