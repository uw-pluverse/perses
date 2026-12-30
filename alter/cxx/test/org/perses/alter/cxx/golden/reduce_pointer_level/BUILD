load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "reduce_pointer_level",
    golden_file = "reduce_pointer_level.golden",
    input_files = ["reduce_pointer_level.c"],
    transformation = "org.perses.alter.cxx.ReducePointerLevelTransformation",
)

alter_transformation_golden_test(
    name = "reduce_pointer_level_none",
    golden_file = "reduce_pointer_level_none.golden",
    input_files = ["reduce_pointer_level_none.c"],
    transformation = "org.perses.alter.cxx.ReducePointerLevelTransformation",
)
