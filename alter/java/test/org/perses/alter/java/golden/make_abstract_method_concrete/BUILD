load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "make_abstract_method_concrete",
    golden_file = "make_abstract_method_concrete.golden",
    input_files = ["make_abstract_method_concrete.java.txt"],
    transformation = "org.perses.alter.java.MakeAbstractMethodConcreteTransformation",
)

alter_transformation_golden_test(
    name = "make_abstract_method_concrete_none",
    golden_file = "make_abstract_method_concrete_none.golden",
    input_files = ["make_abstract_method_concrete_none.java.txt"],
    transformation = "org.perses.alter.java.MakeAbstractMethodConcreteTransformation",
)
