load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_array",
    golden_file = "remove_array.golden",
    input_files = ["remove_array.c"],
    transformation = "org.perses.astra.cxx.RemoveArrayTransformation",
)

astra_transformation_golden_test(
    name = "remove_array_none",
    golden_file = "remove_array_none.golden",
    input_files = ["remove_array_none.c"],
    transformation = "org.perses.astra.cxx.RemoveArrayTransformation",
)
