load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "rename_fun",
    golden_file = "rename_fun.golden",
    input_files = ["rename_fun.c"],
    transformation = "org.perses.astra.cxx.RenameFunTransformation",
)

astra_transformation_golden_test(
    name = "rename_fun_none",
    golden_file = "rename_fun_none.golden",
    input_files = ["rename_fun_none.c"],
    transformation = "org.perses.astra.cxx.RenameFunTransformation",
)
