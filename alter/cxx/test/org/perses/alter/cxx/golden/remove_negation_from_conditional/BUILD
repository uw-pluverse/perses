load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_negation_from_conditional",
    golden_file = "remove_negation_from_conditional.golden",
    input_files = ["remove_negation_from_conditional.c"],
    transformation = "org.perses.alter.cxx.RemoveNegationFromConditionalTransformation",
)

alter_transformation_golden_test(
    name = "remove_negation_from_conditional_none",
    golden_file = "remove_negation_from_conditional_none.golden",
    input_files = ["remove_negation_from_conditional_none.c"],
    transformation = "org.perses.alter.cxx.RemoveNegationFromConditionalTransformation",
)
