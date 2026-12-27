load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "callexpr_to_value",
    golden_file = "callexpr_to_value.golden",
    input_files = ["callexpr_to_value.c"],
    transformation = "org.perses.astra.cxx.CallExprToValueTransformation",
)

astra_transformation_golden_test(
    name = "callexpr_to_value_aggregate",
    golden_file = "callexpr_to_value_aggregate.golden",
    input_files = ["callexpr_to_value_aggregate.c"],
    transformation = "org.perses.astra.cxx.CallExprToValueTransformation",
)
