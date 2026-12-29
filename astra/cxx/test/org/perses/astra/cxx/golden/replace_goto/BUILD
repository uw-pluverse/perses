load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_goto",
    golden_file = "replace_goto.golden",
    input_files = ["replace_goto.c"],
    transformation = "org.perses.astra.cxx.ReplaceGotoTransformation",
)

astra_transformation_golden_test(
    name = "replace_goto_none",
    golden_file = "replace_goto_none.golden",
    input_files = ["replace_goto_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceGotoTransformation",
)
