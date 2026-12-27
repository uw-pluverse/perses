load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "compound_literal_propagation",
    golden_file = "compound_literal_propagation.golden",
    input_files = ["compound_literal_propagation.c"],
    transformation = "org.perses.astra.cxx.CompoundLiteralPropagationTransformation",
)

astra_transformation_golden_test(
    name = "compound_literal_propagation_none",
    golden_file = "compound_literal_propagation_none.golden",
    input_files = ["compound_literal_propagation_none.c"],
    transformation = "org.perses.astra.cxx.CompoundLiteralPropagationTransformation",
)
