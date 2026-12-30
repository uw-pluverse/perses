load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_identifier",
    golden_file = "replace_identifier.golden",
    input_files = ["replace_identifier.c"],
    transformation = "org.perses.alter.cxx.ReplaceIdentifierTransformation",
)

alter_transformation_golden_test(
    name = "replace_identifier_evaluation_order",
    golden_file = "replace_identifier_evaluation_order.golden",
    input_files = ["replace_identifier_evaluation_order.c"],
    transformation = "org.perses.alter.cxx.ReplaceIdentifierTransformation",
)

alter_transformation_golden_test(
    name = "replace_identifier_none",
    golden_file = "replace_identifier_none.golden",
    input_files = ["replace_identifier_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceIdentifierTransformation",
)
