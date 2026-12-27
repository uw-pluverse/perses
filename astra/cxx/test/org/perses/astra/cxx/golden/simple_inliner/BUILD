load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simple_inliner",
    golden_file = "simple_inliner.golden",
    input_files = ["simple_inliner.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)

astra_transformation_golden_test(
    name = "simple_inliner_knr",
    golden_file = "simple_inliner_knr.golden",
    input_files = ["simple_inliner_knr.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)

astra_transformation_golden_test(
    name = "simple_inliner_none",
    golden_file = "simple_inliner_none.golden",
    input_files = ["simple_inliner_none.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)
