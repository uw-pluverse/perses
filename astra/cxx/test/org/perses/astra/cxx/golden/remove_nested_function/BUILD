load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_nested_function",
    golden_file = "remove_nested_function.golden",
    input_files = ["remove_nested_function.c"],
    transformation = "org.perses.astra.cxx.RemoveNestedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "remove_nested_function_none",
    golden_file = "remove_nested_function_none.golden",
    input_files = ["remove_nested_function_none.c"],
    transformation = "org.perses.astra.cxx.RemoveNestedFunctionTransformation",
)
