load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "combine_local_var",
    golden_file = "combine_local_var.golden",
    input_files = ["combine_local_var.c"],
    transformation = "org.perses.astra.cxx.CombineLocalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "combine_local_var_none",
    golden_file = "combine_local_var_none.golden",
    input_files = ["combine_local_var_none.c"],
    transformation = "org.perses.astra.cxx.CombineLocalVarDeclTransformation",
)
