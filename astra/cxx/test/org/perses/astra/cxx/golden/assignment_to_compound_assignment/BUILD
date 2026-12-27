load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "assignment_to_compound_assignment",
    golden_file = "assignment_to_compound_assignment.golden",
    input_files = ["assignment_to_compound_assignment.c"],
    transformation = "org.perses.astra.cxx.AssignmentToCompoundAssignmentTransformation",
)

astra_transformation_golden_test(
    name = "assignment_to_compound_assignment_none",
    golden_file = "assignment_to_compound_assignment_none.golden",
    input_files = ["assignment_to_compound_assignment_none.c"],
    transformation = "org.perses.astra.cxx.AssignmentToCompoundAssignmentTransformation",
)
