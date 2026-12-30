load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simplify_call_expr",
    golden_file = "simplify_call_expr.golden",
    input_files = ["simplify_call_expr.c"],
    transformation = "org.perses.alter.cxx.SimplifyCallExprTransformation",
)

alter_transformation_golden_test(
    name = "simplify_call_expr_no_calls",
    golden_file = "simplify_call_expr_no_calls.golden",
    input_files = ["simplify_call_expr_no_calls.c"],
    transformation = "org.perses.alter.cxx.SimplifyCallExprTransformation",
)
