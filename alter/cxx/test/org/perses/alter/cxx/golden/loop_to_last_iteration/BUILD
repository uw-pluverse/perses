load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "loop_to_last_iteration",
    golden_file = "loop_to_last_iteration.golden",
    input_files = ["loop_to_last_iteration.c"],
    transformation = "org.perses.alter.cxx.LoopToLastIterationTransformation",
)

alter_transformation_golden_test(
    name = "loop_to_last_iteration_none",
    golden_file = "loop_to_last_iteration_none.golden",
    input_files = ["loop_to_last_iteration_none.c"],
    transformation = "org.perses.alter.cxx.LoopToLastIterationTransformation",
)
