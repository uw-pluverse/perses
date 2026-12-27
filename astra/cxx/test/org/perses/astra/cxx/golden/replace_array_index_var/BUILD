load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_array_index_var",
    golden_file = "replace_array_index_var.golden",
    input_files = ["replace_array_index_var.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayIndexVarTransformation",
)

astra_transformation_golden_test(
    name = "replace_array_index_var_none",
    golden_file = "replace_array_index_var_none.golden",
    input_files = ["replace_array_index_var_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayIndexVarTransformation",
)
