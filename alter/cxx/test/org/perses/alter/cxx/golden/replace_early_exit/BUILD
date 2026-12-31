load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_early_exit",
    golden_file = "replace_early_exit.golden",
    input_files = ["replace_early_exit.c"],
    transformation = "org.perses.alter.cxx.ReplaceEarlyExitTransformation",
)

alter_transformation_golden_test(
    name = "replace_early_exit_none",
    golden_file = "replace_early_exit_none.golden",
    input_files = ["replace_early_exit_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceEarlyExitTransformation",
)
