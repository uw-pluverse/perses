load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_type_with_supertype",
    golden_file = "replace_type_with_supertype.golden",
    input_files = ["replace_type_with_supertype.java.txt"],
    transformation = "org.perses.alter.java.ReplaceTypeWithSupertypeTransformation",
)

alter_transformation_golden_test(
    name = "replace_type_with_supertype_none",
    golden_file = "replace_type_with_supertype_none.golden",
    input_files = ["replace_type_with_supertype_none.java.txt"],
    transformation = "org.perses.alter.java.ReplaceTypeWithSupertypeTransformation",
)
