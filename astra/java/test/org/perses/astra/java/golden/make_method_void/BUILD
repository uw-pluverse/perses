load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "make_method_void",
    golden_file = "make_method_void.golden",
    input_files = ["make_method_void.java.txt"],
    transformation = "org.perses.astra.java.MakeMethodVoidTransformation",
)

astra_transformation_golden_test(
    name = "make_method_void_none",
    golden_file = "make_method_void_none.golden",
    input_files = ["make_method_void_none.java.txt"],
    transformation = "org.perses.astra.java.MakeMethodVoidTransformation",
)
