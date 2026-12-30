load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "move_function_body",
    golden_file = "move_function_body.golden",
    input_files = ["move_function_body.c"],
    transformation = "org.perses.alter.cxx.MoveFunctionBodyTransformation",
)

alter_transformation_golden_test(
    name = "move_function_body_none",
    golden_file = "move_function_body_none.golden",
    input_files = ["move_function_body_none.c"],
    transformation = "org.perses.alter.cxx.MoveFunctionBodyTransformation",
)
