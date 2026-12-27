load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_function_def_with_decl",
    golden_file = "replace_function_def_with_decl.golden",
    input_files = ["replace_function_def_with_decl.c"],
    transformation = "org.perses.astra.cxx.ReplaceFunctionDefWithDeclTransformation",
)
