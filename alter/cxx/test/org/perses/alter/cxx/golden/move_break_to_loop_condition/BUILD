load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "move_break_to_loop_condition",
    golden_file = "move_break_to_loop_condition.golden",
    input_files = ["move_break_to_loop_condition.c"],
    transformation = "org.perses.alter.cxx.MoveBreakToLoopConditionTransformation",
)

alter_transformation_golden_test(
    name = "move_break_to_loop_condition_none",
    golden_file = "move_break_to_loop_condition_none.golden",
    input_files = ["move_break_to_loop_condition_none.c"],
    transformation = "org.perses.alter.cxx.MoveBreakToLoopConditionTransformation",
)
