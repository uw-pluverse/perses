load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "compound_literal_propagation",
    golden_file = "compound_literal_propagation.golden",
    input_files = ["compound_literal_propagation.c"],
    transformation = "org.perses.alter.cxx.CompoundLiteralPropagationTransformation",
)

alter_transformation_golden_test(
    name = "compound_literal_propagation_none",
    golden_file = "compound_literal_propagation_none.golden",
    input_files = ["compound_literal_propagation_none.c"],
    transformation = "org.perses.alter.cxx.CompoundLiteralPropagationTransformation",
)
