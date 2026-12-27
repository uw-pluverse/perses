load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "lift_assignment_expr",
    golden_file = "lift_assignment_expr.golden",
    input_files = ["lift_assignment_expr.c"],
    transformation = "org.perses.astra.cxx.LiftAssignmentExprTransformation",
)

astra_transformation_golden_test(
    name = "lift_assignment_expr_none",
    golden_file = "lift_assignment_expr_none.golden",
    input_files = ["lift_assignment_expr_none.c"],
    transformation = "org.perses.astra.cxx.LiftAssignmentExprTransformation",
)
