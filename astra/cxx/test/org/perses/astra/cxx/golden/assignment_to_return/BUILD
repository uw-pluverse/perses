load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "assignment_to_return",
    golden_file = "assignment_to_return.golden",
    input_files = ["assignment_to_return.c"],
    transformation = "org.perses.astra.cxx.AssignmentToReturnTransformation",
)

astra_transformation_golden_test(
    name = "assignment_to_return_none",
    golden_file = "assignment_to_return_none.golden",
    input_files = ["assignment_to_return_none.c"],
    transformation = "org.perses.astra.cxx.AssignmentToReturnTransformation",
)
