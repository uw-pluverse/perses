load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_type_parameter",
    golden_file = "remove_type_parameter.golden",
    input_files = ["remove_type_parameter.java.txt"],
    transformation = "org.perses.alter.java.RemoveTypeParameterTransformation",
)

alter_transformation_golden_test(
    name = "remove_type_parameter_none",
    golden_file = "remove_type_parameter_none.golden",
    input_files = ["remove_type_parameter_none.java.txt"],
    transformation = "org.perses.alter.java.RemoveTypeParameterTransformation",
)
