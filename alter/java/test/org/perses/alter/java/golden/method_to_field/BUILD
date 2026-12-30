load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "method_to_field",
    golden_file = "method_to_field.golden",
    input_files = ["method_to_field.java.txt"],
    transformation = "org.perses.alter.java.MethodToFieldTransformation",
)

alter_transformation_golden_test(
    name = "method_to_field_none",
    golden_file = "method_to_field_none.golden",
    input_files = ["method_to_field_none.java.txt"],
    transformation = "org.perses.alter.java.MethodToFieldTransformation",
)
