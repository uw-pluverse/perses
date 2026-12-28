load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "inline_tag_definition",
    golden_file = "inline_tag_definition.golden",
    input_files = ["inline_tag_definition.c"],
    transformation = "org.perses.astra.cxx.InlineTagDefinitionTransformation",
)

astra_transformation_golden_test(
    name = "inline_tag_definition_none",
    golden_file = "inline_tag_definition_none.golden",
    input_files = ["inline_tag_definition_none.c"],
    transformation = "org.perses.astra.cxx.InlineTagDefinitionTransformation",
)
