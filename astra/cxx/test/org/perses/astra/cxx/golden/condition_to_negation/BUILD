load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "condition_to_negation",
    golden_file = "condition_to_negation.golden",
    input_files = ["condition_to_negation.c"],
    transformation = "org.perses.astra.cxx.ConditionToNegationTransformation",
)

astra_transformation_golden_test(
    name = "condition_to_negation_none",
    golden_file = "condition_to_negation_none.golden",
    input_files = ["condition_to_negation_none.c"],
    transformation = "org.perses.astra.cxx.ConditionToNegationTransformation",
)
