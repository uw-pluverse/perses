load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "inline_local_variable",
    golden_file = "inline_local_variable.golden",
    input_files = ["inline_local_variable.java.txt"],
    transformation = "org.perses.astra.java.InlineLocalVariableTransformation",
)

astra_transformation_golden_test(
    name = "inline_local_variable_none",
    golden_file = "inline_local_variable_none.golden",
    input_files = ["inline_local_variable_none.java.txt"],
    transformation = "org.perses.astra.java.InlineLocalVariableTransformation",
)
