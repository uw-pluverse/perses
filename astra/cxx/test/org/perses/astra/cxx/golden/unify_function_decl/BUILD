load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "unify_function_decl",
    golden_file = "unify_function_decl.golden",
    input_files = ["unify_function_decl.c"],
    transformation = "org.perses.astra.cxx.UnifyFunctionDeclTransformation",
)

astra_transformation_golden_test(
    name = "unify_function_decl_none",
    golden_file = "unify_function_decl_none.golden",
    input_files = ["unify_function_decl_none.c"],
    transformation = "org.perses.astra.cxx.UnifyFunctionDeclTransformation",
)
