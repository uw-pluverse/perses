load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "compound_assignment_to_increment",
    golden_file = "compound_assignment_to_increment.golden",
    input_files = ["compound_assignment_to_increment.c"],
    transformation = "org.perses.astra.cxx.CompoundAssignmentToIncrementTransformation",
)

astra_transformation_golden_test(
    name = "compound_assignment_to_increment_none",
    golden_file = "compound_assignment_to_increment_none.golden",
    input_files = ["compound_assignment_to_increment_none.c"],
    transformation = "org.perses.astra.cxx.CompoundAssignmentToIncrementTransformation",
)
