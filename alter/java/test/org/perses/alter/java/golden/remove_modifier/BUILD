load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_modifier",
    golden_file = "remove_modifier.golden",
    input_files = ["remove_modifier.java.txt"],
    transformation = "org.perses.alter.java.RemoveModifierTransformation",
)
