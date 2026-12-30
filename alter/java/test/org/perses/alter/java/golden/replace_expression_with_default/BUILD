load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_expression_with_default",
    golden_file = "replace_expression_with_default.golden",
    input_files = ["replace_expression_with_default.java.txt"],
    transformation = "org.perses.alter.java.ReplaceExpressionWithDefaultTransformation",
)

alter_transformation_golden_test(
    name = "replace_expression_with_default_none",
    golden_file = "replace_expression_with_default_none.golden",
    input_files = ["replace_expression_with_default_none.java.txt"],
    transformation = "org.perses.alter.java.ReplaceExpressionWithDefaultTransformation",
)
