load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_type_parameter",
    golden_file = "remove_type_parameter.golden",
    input_files = ["remove_type_parameter.java.txt"],
    transformation = "org.perses.astra.java.RemoveTypeParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter_none",
    golden_file = "remove_type_parameter_none.golden",
    input_files = ["remove_type_parameter_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveTypeParameterTransformation",
)
