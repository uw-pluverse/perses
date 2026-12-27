load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "move_function_body",
    golden_file = "move_function_body.golden",
    input_files = ["move_function_body.c"],
    transformation = "org.perses.astra.cxx.MoveFunctionBodyTransformation",
)

astra_transformation_golden_test(
    name = "move_function_body_none",
    golden_file = "move_function_body_none.golden",
    input_files = ["move_function_body_none.c"],
    transformation = "org.perses.astra.cxx.MoveFunctionBodyTransformation",
)
