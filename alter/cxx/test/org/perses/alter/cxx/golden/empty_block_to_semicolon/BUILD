load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "empty_block_to_semicolon",
    golden_file = "empty_block_to_semicolon.golden",
    input_files = ["empty_block_to_semicolon.c"],
    transformation = "org.perses.alter.cxx.EmptyBlockToSemicolonTransformation",
)

alter_transformation_golden_test(
    name = "empty_block_to_semicolon_none",
    golden_file = "empty_block_to_semicolon_none.golden",
    input_files = ["empty_block_to_semicolon_none.c"],
    transformation = "org.perses.alter.cxx.EmptyBlockToSemicolonTransformation",
)
