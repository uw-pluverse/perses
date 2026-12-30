load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "drop_receiver_qualifier",
    golden_file = "drop_receiver_qualifier.golden",
    input_files = ["drop_receiver_qualifier.java.txt"],
    transformation = "org.perses.alter.java.DropReceiverQualifierTransformation",
)

alter_transformation_golden_test(
    name = "drop_receiver_qualifier_none",
    golden_file = "drop_receiver_qualifier_none.golden",
    input_files = ["drop_receiver_qualifier_none.java.txt"],
    transformation = "org.perses.alter.java.DropReceiverQualifierTransformation",
)
