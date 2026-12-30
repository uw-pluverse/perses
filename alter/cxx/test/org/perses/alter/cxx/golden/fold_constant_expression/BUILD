load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "fold_constant_expression",
    golden_file = "fold_constant_expression.golden",
    input_files = ["fold_constant_expression.c"],
    transformation = "org.perses.alter.cxx.FoldConstantExpressionTransformation",
)

alter_transformation_golden_test(
    name = "fold_constant_expression_none",
    golden_file = "fold_constant_expression_none.golden",
    input_files = ["fold_constant_expression_none.c"],
    transformation = "org.perses.alter.cxx.FoldConstantExpressionTransformation",
)
