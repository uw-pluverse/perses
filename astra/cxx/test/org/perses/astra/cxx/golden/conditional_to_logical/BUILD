load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "conditional_to_logical",
    golden_file = "conditional_to_logical.golden",
    input_files = ["conditional_to_logical.c"],
    transformation = "org.perses.astra.cxx.ConditionalToLogicalTransformation",
)

astra_transformation_golden_test(
    name = "conditional_to_logical_none",
    golden_file = "conditional_to_logical_none.golden",
    input_files = ["conditional_to_logical_none.c"],
    transformation = "org.perses.astra.cxx.ConditionalToLogicalTransformation",
)
