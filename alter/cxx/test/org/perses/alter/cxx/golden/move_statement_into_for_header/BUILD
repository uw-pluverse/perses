load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "move_statement_into_for_header",
    golden_file = "move_statement_into_for_header.golden",
    input_files = ["move_statement_into_for_header.c"],
    transformation = "org.perses.alter.cxx.MoveStatementIntoForHeaderTransformation",
)

alter_transformation_golden_test(
    name = "move_statement_into_for_header_none",
    golden_file = "move_statement_into_for_header_none.golden",
    input_files = ["move_statement_into_for_header_none.c"],
    transformation = "org.perses.alter.cxx.MoveStatementIntoForHeaderTransformation",
)
