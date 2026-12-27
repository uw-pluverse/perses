load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_unused_var",
    golden_file = "remove_unused_var.golden",
    input_files = ["remove_unused_var.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_var_struct",
    golden_file = "remove_unused_var_struct.golden",
    input_files = ["remove_unused_var_struct.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_var_all_used",
    golden_file = "remove_unused_var_all_used.golden",
    input_files = ["remove_unused_var_all_used.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)
