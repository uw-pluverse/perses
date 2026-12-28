load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "return_value_to_zero",
    golden_file = "return_value_to_zero.golden",
    input_files = ["return_value_to_zero.c"],
    transformation = "org.perses.astra.cxx.ReturnValueToZeroTransformation",
)

astra_transformation_golden_test(
    name = "return_value_to_zero_none",
    golden_file = "return_value_to_zero_none.golden",
    input_files = ["return_value_to_zero_none.c"],
    transformation = "org.perses.astra.cxx.ReturnValueToZeroTransformation",
)
