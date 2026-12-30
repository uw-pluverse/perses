load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "callexpr_to_value",
    golden_file = "callexpr_to_value.golden",
    input_files = ["callexpr_to_value.c"],
    transformation = "org.perses.alter.cxx.CallExprToValueTransformation",
)

alter_transformation_golden_test(
    name = "callexpr_to_value_aggregate",
    golden_file = "callexpr_to_value_aggregate.golden",
    input_files = ["callexpr_to_value_aggregate.c"],
    transformation = "org.perses.alter.cxx.CallExprToValueTransformation",
)
