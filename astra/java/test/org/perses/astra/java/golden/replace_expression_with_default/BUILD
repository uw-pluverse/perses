load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_expression_with_default",
    golden_file = "replace_expression_with_default.golden",
    input_files = ["replace_expression_with_default.java.txt"],
    transformation = "org.perses.astra.java.ReplaceExpressionWithDefaultTransformation",
)

astra_transformation_golden_test(
    name = "replace_expression_with_default_none",
    golden_file = "replace_expression_with_default_none.golden",
    input_files = ["replace_expression_with_default_none.java.txt"],
    transformation = "org.perses.astra.java.ReplaceExpressionWithDefaultTransformation",
)
