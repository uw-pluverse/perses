load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simple_inliner",
    golden_file = "simple_inliner.golden",
    input_files = ["simple_inliner.c"],
    transformation = "org.perses.alter.cxx.SimpleInlinerTransformation",
)

alter_transformation_golden_test(
    name = "simple_inliner_knr",
    golden_file = "simple_inliner_knr.golden",
    input_files = ["simple_inliner_knr.c"],
    transformation = "org.perses.alter.cxx.SimpleInlinerTransformation",
)

alter_transformation_golden_test(
    name = "simple_inliner_none",
    golden_file = "simple_inliner_none.golden",
    input_files = ["simple_inliner_none.c"],
    transformation = "org.perses.alter.cxx.SimpleInlinerTransformation",
)
