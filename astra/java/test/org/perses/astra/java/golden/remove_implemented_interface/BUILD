load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_implemented_interface",
    golden_file = "remove_implemented_interface.golden",
    input_files = ["remove_implemented_interface.java.txt"],
    transformation = "org.perses.astra.java.RemoveImplementedInterfaceTransformation",
)

astra_transformation_golden_test(
    name = "remove_implemented_interface_none",
    golden_file = "remove_implemented_interface_none.golden",
    input_files = ["remove_implemented_interface_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveImplementedInterfaceTransformation",
)
