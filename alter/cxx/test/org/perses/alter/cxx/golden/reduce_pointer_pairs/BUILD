load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "reduce_pointer_pairs",
    golden_file = "reduce_pointer_pairs.golden",
    input_files = ["reduce_pointer_pairs.c"],
    transformation = "org.perses.alter.cxx.ReducePointerPairsTransformation",
)

alter_transformation_golden_test(
    name = "reduce_pointer_pairs_none",
    golden_file = "reduce_pointer_pairs_none.golden",
    input_files = ["reduce_pointer_pairs_none.c"],
    transformation = "org.perses.alter.cxx.ReducePointerPairsTransformation",
)
