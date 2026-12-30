load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "conditional_to_logical",
    golden_file = "conditional_to_logical.golden",
    input_files = ["conditional_to_logical.c"],
    transformation = "org.perses.alter.cxx.ConditionalToLogicalTransformation",
)

alter_transformation_golden_test(
    name = "conditional_to_logical_none",
    golden_file = "conditional_to_logical_none.golden",
    input_files = ["conditional_to_logical_none.c"],
    transformation = "org.perses.alter.cxx.ConditionalToLogicalTransformation",
)
