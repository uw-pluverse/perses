load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "method_to_field",
    golden_file = "method_to_field.golden",
    input_files = ["method_to_field.java.txt"],
    transformation = "org.perses.astra.java.MethodToFieldTransformation",
)

astra_transformation_golden_test(
    name = "method_to_field_none",
    golden_file = "method_to_field_none.golden",
    input_files = ["method_to_field_none.java.txt"],
    transformation = "org.perses.astra.java.MethodToFieldTransformation",
)
