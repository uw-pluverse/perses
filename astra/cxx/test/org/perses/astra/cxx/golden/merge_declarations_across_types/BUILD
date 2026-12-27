load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "merge_declarations_across_types",
    golden_file = "merge_declarations_across_types.golden",
    input_files = ["merge_declarations_across_types.c"],
    transformation = "org.perses.astra.cxx.MergeDeclarationsAcrossTypesTransformation",
)

astra_transformation_golden_test(
    name = "merge_declarations_across_types_none",
    golden_file = "merge_declarations_across_types_none.golden",
    input_files = ["merge_declarations_across_types_none.c"],
    transformation = "org.perses.astra.cxx.MergeDeclarationsAcrossTypesTransformation",
)
