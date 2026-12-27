load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "reduce_pointer_pairs",
    golden_file = "reduce_pointer_pairs.golden",
    input_files = ["reduce_pointer_pairs.c"],
    transformation = "org.perses.astra.cxx.ReducePointerPairsTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_pairs_none",
    golden_file = "reduce_pointer_pairs_none.golden",
    input_files = ["reduce_pointer_pairs_none.c"],
    transformation = "org.perses.astra.cxx.ReducePointerPairsTransformation",
)
