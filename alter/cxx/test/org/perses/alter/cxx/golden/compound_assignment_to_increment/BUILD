load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "compound_assignment_to_increment",
    golden_file = "compound_assignment_to_increment.golden",
    input_files = ["compound_assignment_to_increment.c"],
    transformation = "org.perses.alter.cxx.CompoundAssignmentToIncrementTransformation",
)

alter_transformation_golden_test(
    name = "compound_assignment_to_increment_none",
    golden_file = "compound_assignment_to_increment_none.golden",
    input_files = ["compound_assignment_to_increment_none.c"],
    transformation = "org.perses.alter.cxx.CompoundAssignmentToIncrementTransformation",
)
