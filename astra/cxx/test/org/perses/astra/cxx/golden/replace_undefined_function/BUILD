load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_undefined_function",
    golden_file = "replace_undefined_function.golden",
    input_files = ["replace_undefined_function.c"],
    transformation = "org.perses.astra.cxx.ReplaceUndefinedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "replace_undefined_function_none",
    golden_file = "replace_undefined_function_none.golden",
    input_files = ["replace_undefined_function_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceUndefinedFunctionTransformation",
)
