load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "expression_propagation",
    golden_file = "expression_propagation.golden",
    input_files = ["expression_propagation.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation_cast",
    golden_file = "expression_propagation_cast.golden",
    input_files = ["expression_propagation_cast.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation_evaluation_order",
    golden_file = "expression_propagation_evaluation_order.golden",
    input_files = ["expression_propagation_evaluation_order.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation_none",
    golden_file = "expression_propagation_none.golden",
    input_files = ["expression_propagation_none.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)
