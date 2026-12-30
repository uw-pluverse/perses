load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "lift_assignment_expr",
    golden_file = "lift_assignment_expr.golden",
    input_files = ["lift_assignment_expr.c"],
    transformation = "org.perses.alter.cxx.LiftAssignmentExprTransformation",
)

alter_transformation_golden_test(
    name = "lift_assignment_expr_none",
    golden_file = "lift_assignment_expr_none.golden",
    input_files = ["lift_assignment_expr_none.c"],
    transformation = "org.perses.alter.cxx.LiftAssignmentExprTransformation",
)
