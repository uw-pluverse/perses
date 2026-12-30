load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "make_method_void",
    golden_file = "make_method_void.golden",
    input_files = ["make_method_void.java.txt"],
    transformation = "org.perses.alter.java.MakeMethodVoidTransformation",
)

alter_transformation_golden_test(
    name = "make_method_void_none",
    golden_file = "make_method_void_none.golden",
    input_files = ["make_method_void_none.java.txt"],
    transformation = "org.perses.alter.java.MakeMethodVoidTransformation",
)
