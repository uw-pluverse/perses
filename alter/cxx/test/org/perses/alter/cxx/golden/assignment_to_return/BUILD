load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "assignment_to_return",
    golden_file = "assignment_to_return.golden",
    input_files = ["assignment_to_return.c"],
    transformation = "org.perses.alter.cxx.AssignmentToReturnTransformation",
)

alter_transformation_golden_test(
    name = "assignment_to_return_none",
    golden_file = "assignment_to_return_none.golden",
    input_files = ["assignment_to_return_none.c"],
    transformation = "org.perses.alter.cxx.AssignmentToReturnTransformation",
)
