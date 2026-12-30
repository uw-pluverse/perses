load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "unwrap_loop",
    golden_file = "unwrap_loop.golden",
    input_files = ["unwrap_loop.c"],
    transformation = "org.perses.alter.cxx.UnwrapLoopTransformation",
)

alter_transformation_golden_test(
    name = "unwrap_loop_none",
    golden_file = "unwrap_loop_none.golden",
    input_files = ["unwrap_loop_none.c"],
    transformation = "org.perses.alter.cxx.UnwrapLoopTransformation",
)
