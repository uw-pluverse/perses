load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "rename_var",
    golden_file = "rename_var.golden",
    input_files = ["rename_var.c"],
    transformation = "org.perses.astra.cxx.RenameVarTransformation",
)

astra_transformation_golden_test(
    name = "rename_var_none",
    golden_file = "rename_var_none.golden",
    input_files = ["rename_var_none.c"],
    transformation = "org.perses.astra.cxx.RenameVarTransformation",
)
