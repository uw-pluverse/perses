load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_goto",
    golden_file = "replace_goto.golden",
    input_files = ["replace_goto.c"],
    transformation = "org.perses.alter.cxx.ReplaceGotoTransformation",
)

alter_transformation_golden_test(
    name = "replace_goto_none",
    golden_file = "replace_goto_none.golden",
    input_files = ["replace_goto_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceGotoTransformation",
)
