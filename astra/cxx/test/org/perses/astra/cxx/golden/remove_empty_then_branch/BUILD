load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_empty_then_branch",
    golden_file = "remove_empty_then_branch.golden",
    input_files = ["remove_empty_then_branch.c"],
    transformation = "org.perses.astra.cxx.RemoveEmptyThenBranchTransformation",
)

astra_transformation_golden_test(
    name = "remove_empty_then_branch_none",
    golden_file = "remove_empty_then_branch_none.golden",
    input_files = ["remove_empty_then_branch_none.c"],
    transformation = "org.perses.astra.cxx.RemoveEmptyThenBranchTransformation",
)
