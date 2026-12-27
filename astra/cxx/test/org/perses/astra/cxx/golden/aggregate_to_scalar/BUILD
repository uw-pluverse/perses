load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "aggregate_to_scalar_global_array",
    golden_file = "aggregate_to_scalar_global_array.golden",
    input_files = ["aggregate_to_scalar_global_array.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_struct_members",
    golden_file = "aggregate_to_scalar_struct_members.golden",
    input_files = ["aggregate_to_scalar_struct_members.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_two_aggregates",
    golden_file = "aggregate_to_scalar_two_aggregates.golden",
    input_files = ["aggregate_to_scalar_two_aggregates.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_mixed",
    golden_file = "aggregate_to_scalar_mixed.golden",
    input_files = ["aggregate_to_scalar_mixed.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_parameter",
    golden_file = "aggregate_to_scalar_parameter.golden",
    input_files = ["aggregate_to_scalar_parameter.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)
