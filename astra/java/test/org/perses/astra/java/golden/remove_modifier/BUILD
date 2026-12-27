load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_modifier",
    golden_file = "remove_modifier.golden",
    input_files = ["remove_modifier.java.txt"],
    transformation = "org.perses.astra.java.RemoveModifierTransformation",
)
