load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "condition_to_negation",
    golden_file = "condition_to_negation.golden",
    input_files = ["condition_to_negation.c"],
    transformation = "org.perses.alter.cxx.ConditionToNegationTransformation",
)

alter_transformation_golden_test(
    name = "condition_to_negation_none",
    golden_file = "condition_to_negation_none.golden",
    input_files = ["condition_to_negation_none.c"],
    transformation = "org.perses.alter.cxx.ConditionToNegationTransformation",
)
