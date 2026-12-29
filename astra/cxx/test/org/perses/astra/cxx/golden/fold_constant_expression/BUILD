load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "fold_constant_expression",
    golden_file = "fold_constant_expression.golden",
    input_files = ["fold_constant_expression.c"],
    transformation = "org.perses.astra.cxx.FoldConstantExpressionTransformation",
)

astra_transformation_golden_test(
    name = "fold_constant_expression_none",
    golden_file = "fold_constant_expression_none.golden",
    input_files = ["fold_constant_expression_none.c"],
    transformation = "org.perses.astra.cxx.FoldConstantExpressionTransformation",
)
