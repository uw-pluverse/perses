load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "promote_function_to_main",
    golden_file = "promote_function_to_main.golden",
    input_files = ["promote_function_to_main.c"],
    transformation = "org.perses.alter.cxx.PromoteFunctionToMainTransformation",
)

alter_transformation_golden_test(
    name = "promote_function_to_main_return_type",
    golden_file = "promote_function_to_main_return_type.golden",
    input_files = ["promote_function_to_main_return_type.c"],
    transformation = "org.perses.alter.cxx.PromoteFunctionToMainTransformation",
)

alter_transformation_golden_test(
    name = "promote_function_to_main_return_zero",
    golden_file = "promote_function_to_main_return_zero.golden",
    input_files = ["promote_function_to_main_return_zero.c"],
    transformation = "org.perses.alter.cxx.PromoteFunctionToMainTransformation",
)

alter_transformation_golden_test(
    name = "promote_function_to_main_keeps_statements",
    golden_file = "promote_function_to_main_keeps_statements.golden",
    input_files = ["promote_function_to_main_keeps_statements.c"],
    transformation = "org.perses.alter.cxx.PromoteFunctionToMainTransformation",
)

alter_transformation_golden_test(
    name = "promote_function_to_main_none",
    golden_file = "promote_function_to_main_none.golden",
    input_files = ["promote_function_to_main_none.c"],
    transformation = "org.perses.alter.cxx.PromoteFunctionToMainTransformation",
)
