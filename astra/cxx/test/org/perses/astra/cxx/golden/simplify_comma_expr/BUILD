load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simplify_comma_expr",
    golden_file = "simplify_comma_expr.golden",
    input_files = ["simplify_comma_expr.c"],
    transformation = "org.perses.astra.cxx.SimplifyCommaExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_comma_expr_none",
    golden_file = "simplify_comma_expr_none.golden",
    input_files = ["simplify_comma_expr_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyCommaExprTransformation",
)
