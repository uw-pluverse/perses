load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simplify_call_expr",
    golden_file = "simplify_call_expr.golden",
    input_files = ["simplify_call_expr.c"],
    transformation = "org.perses.astra.cxx.SimplifyCallExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_call_expr_no_calls",
    golden_file = "simplify_call_expr_no_calls.golden",
    input_files = ["simplify_call_expr_no_calls.c"],
    transformation = "org.perses.astra.cxx.SimplifyCallExprTransformation",
)
