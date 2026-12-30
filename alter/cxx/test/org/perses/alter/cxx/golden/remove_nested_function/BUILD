load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_nested_function",
    golden_file = "remove_nested_function.golden",
    input_files = ["remove_nested_function.c"],
    transformation = "org.perses.alter.cxx.RemoveNestedFunctionTransformation",
)

alter_transformation_golden_test(
    name = "remove_nested_function_none",
    golden_file = "remove_nested_function_none.golden",
    input_files = ["remove_nested_function_none.c"],
    transformation = "org.perses.alter.cxx.RemoveNestedFunctionTransformation",
)
