load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "make_abstract_method_concrete",
    golden_file = "make_abstract_method_concrete.golden",
    input_files = ["make_abstract_method_concrete.java.txt"],
    transformation = "org.perses.astra.java.MakeAbstractMethodConcreteTransformation",
)

astra_transformation_golden_test(
    name = "make_abstract_method_concrete_none",
    golden_file = "make_abstract_method_concrete_none.golden",
    input_files = ["make_abstract_method_concrete_none.java.txt"],
    transformation = "org.perses.astra.java.MakeAbstractMethodConcreteTransformation",
)
