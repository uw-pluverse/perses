load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_empty_then_branch",
    golden_file = "remove_empty_then_branch.golden",
    input_files = ["remove_empty_then_branch.c"],
    transformation = "org.perses.alter.cxx.RemoveEmptyThenBranchTransformation",
)

alter_transformation_golden_test(
    name = "remove_empty_then_branch_none",
    golden_file = "remove_empty_then_branch_none.golden",
    input_files = ["remove_empty_then_branch_none.c"],
    transformation = "org.perses.alter.cxx.RemoveEmptyThenBranchTransformation",
)
