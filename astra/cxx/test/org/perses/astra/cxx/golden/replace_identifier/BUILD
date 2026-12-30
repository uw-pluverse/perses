load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_identifier",
    golden_file = "replace_identifier.golden",
    input_files = ["replace_identifier.c"],
    transformation = "org.perses.astra.cxx.ReplaceIdentifierTransformation",
)

astra_transformation_golden_test(
    name = "replace_identifier_evaluation_order",
    golden_file = "replace_identifier_evaluation_order.golden",
    input_files = ["replace_identifier_evaluation_order.c"],
    transformation = "org.perses.astra.cxx.ReplaceIdentifierTransformation",
)

astra_transformation_golden_test(
    name = "replace_identifier_none",
    golden_file = "replace_identifier_none.golden",
    input_files = ["replace_identifier_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceIdentifierTransformation",
)
