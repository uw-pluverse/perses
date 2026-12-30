load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "count_down_loop",
    golden_file = "count_down_loop.golden",
    input_files = ["count_down_loop.c"],
    transformation = "org.perses.alter.cxx.CountDownLoopTransformation",
)

alter_transformation_golden_test(
    name = "count_down_loop_none",
    golden_file = "count_down_loop_none.golden",
    input_files = ["count_down_loop_none.c"],
    transformation = "org.perses.alter.cxx.CountDownLoopTransformation",
)
