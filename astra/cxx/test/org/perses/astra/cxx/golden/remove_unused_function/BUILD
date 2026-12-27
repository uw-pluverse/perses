load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_unused_function",
    golden_file = "remove_unused_function.golden",
    input_files = ["remove_unused_function.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedFunctionTransformation",
)
