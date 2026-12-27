load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_type_with_supertype",
    golden_file = "replace_type_with_supertype.golden",
    input_files = ["replace_type_with_supertype.java.txt"],
    transformation = "org.perses.astra.java.ReplaceTypeWithSupertypeTransformation",
)

astra_transformation_golden_test(
    name = "replace_type_with_supertype_none",
    golden_file = "replace_type_with_supertype_none.golden",
    input_files = ["replace_type_with_supertype_none.java.txt"],
    transformation = "org.perses.astra.java.ReplaceTypeWithSupertypeTransformation",
)
