load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "merge_declarations_across_types",
    golden_file = "merge_declarations_across_types.golden",
    input_files = ["merge_declarations_across_types.c"],
    transformation = "org.perses.alter.cxx.MergeDeclarationsAcrossTypesTransformation",
)

alter_transformation_golden_test(
    name = "merge_declarations_across_types_none",
    golden_file = "merge_declarations_across_types_none.golden",
    input_files = ["merge_declarations_across_types_none.c"],
    transformation = "org.perses.alter.cxx.MergeDeclarationsAcrossTypesTransformation",
)
