load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_implemented_interface",
    golden_file = "remove_implemented_interface.golden",
    input_files = ["remove_implemented_interface.java.txt"],
    transformation = "org.perses.alter.java.RemoveImplementedInterfaceTransformation",
)

alter_transformation_golden_test(
    name = "remove_implemented_interface_none",
    golden_file = "remove_implemented_interface_none.golden",
    input_files = ["remove_implemented_interface_none.java.txt"],
    transformation = "org.perses.alter.java.RemoveImplementedInterfaceTransformation",
)
