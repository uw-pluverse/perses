load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_method_parameter",
    golden_file = "remove_method_parameter.golden",
    input_files = ["remove_method_parameter.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter_none",
    golden_file = "remove_method_parameter_none.golden",
    input_files = ["remove_method_parameter_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter_override_family",
    golden_file = "remove_method_parameter_override_family.golden",
    input_files = ["remove_method_parameter_override_family.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)
