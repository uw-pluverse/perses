load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "binop_simplification",
    golden_file = "binop_simplification.golden",
    input_files = ["binop_simplification.c"],
    transformation = "org.perses.alter.cxx.BinOpSimplificationTransformation",
)

alter_transformation_golden_test(
    name = "binop_simplification_none",
    golden_file = "binop_simplification_none.golden",
    input_files = ["binop_simplification_none.c"],
    transformation = "org.perses.alter.cxx.BinOpSimplificationTransformation",
)
