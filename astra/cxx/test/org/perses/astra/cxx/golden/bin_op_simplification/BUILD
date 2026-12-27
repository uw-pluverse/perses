load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "binop_simplification",
    golden_file = "binop_simplification.golden",
    input_files = ["binop_simplification.c"],
    transformation = "org.perses.astra.cxx.BinOpSimplificationTransformation",
)

astra_transformation_golden_test(
    name = "binop_simplification_none",
    golden_file = "binop_simplification_none.golden",
    input_files = ["binop_simplification_none.c"],
    transformation = "org.perses.astra.cxx.BinOpSimplificationTransformation",
)
