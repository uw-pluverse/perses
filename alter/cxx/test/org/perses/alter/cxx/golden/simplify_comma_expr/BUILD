load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simplify_comma_expr",
    golden_file = "simplify_comma_expr.golden",
    input_files = ["simplify_comma_expr.c"],
    transformation = "org.perses.alter.cxx.SimplifyCommaExprTransformation",
)

alter_transformation_golden_test(
    name = "simplify_comma_expr_none",
    golden_file = "simplify_comma_expr_none.golden",
    input_files = ["simplify_comma_expr_none.c"],
    transformation = "org.perses.alter.cxx.SimplifyCommaExprTransformation",
)
