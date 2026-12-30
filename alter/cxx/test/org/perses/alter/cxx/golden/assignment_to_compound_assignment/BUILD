load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "assignment_to_compound_assignment",
    golden_file = "assignment_to_compound_assignment.golden",
    input_files = ["assignment_to_compound_assignment.c"],
    transformation = "org.perses.alter.cxx.AssignmentToCompoundAssignmentTransformation",
)

alter_transformation_golden_test(
    name = "assignment_to_compound_assignment_none",
    golden_file = "assignment_to_compound_assignment_none.golden",
    input_files = ["assignment_to_compound_assignment_none.c"],
    transformation = "org.perses.alter.cxx.AssignmentToCompoundAssignmentTransformation",
)
