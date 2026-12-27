load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "combine_global_var",
    golden_file = "combine_global_var.golden",
    input_files = ["combine_global_var.c"],
    transformation = "org.perses.astra.cxx.CombineGlobalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "combine_global_var_none",
    golden_file = "combine_global_var_none.golden",
    input_files = ["combine_global_var_none.c"],
    transformation = "org.perses.astra.cxx.CombineGlobalVarDeclTransformation",
)
