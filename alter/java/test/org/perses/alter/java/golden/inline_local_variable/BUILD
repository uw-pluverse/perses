load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "inline_local_variable",
    golden_file = "inline_local_variable.golden",
    input_files = ["inline_local_variable.java.txt"],
    transformation = "org.perses.alter.java.InlineLocalVariableTransformation",
)

alter_transformation_golden_test(
    name = "inline_local_variable_none",
    golden_file = "inline_local_variable_none.golden",
    input_files = ["inline_local_variable_none.java.txt"],
    transformation = "org.perses.alter.java.InlineLocalVariableTransformation",
)
