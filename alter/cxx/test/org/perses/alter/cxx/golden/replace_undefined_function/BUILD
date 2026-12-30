load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_undefined_function",
    golden_file = "replace_undefined_function.golden",
    input_files = ["replace_undefined_function.c"],
    transformation = "org.perses.alter.cxx.ReplaceUndefinedFunctionTransformation",
)

alter_transformation_golden_test(
    name = "replace_undefined_function_none",
    golden_file = "replace_undefined_function_none.golden",
    input_files = ["replace_undefined_function_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceUndefinedFunctionTransformation",
)
