load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "inline_tag_definition",
    golden_file = "inline_tag_definition.golden",
    input_files = ["inline_tag_definition.c"],
    transformation = "org.perses.alter.cxx.InlineTagDefinitionTransformation",
)

alter_transformation_golden_test(
    name = "inline_tag_definition_none",
    golden_file = "inline_tag_definition_none.golden",
    input_files = ["inline_tag_definition_none.c"],
    transformation = "org.perses.alter.cxx.InlineTagDefinitionTransformation",
)
