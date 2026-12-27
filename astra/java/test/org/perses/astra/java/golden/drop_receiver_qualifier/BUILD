load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "drop_receiver_qualifier",
    golden_file = "drop_receiver_qualifier.golden",
    input_files = ["drop_receiver_qualifier.java.txt"],
    transformation = "org.perses.astra.java.DropReceiverQualifierTransformation",
)

astra_transformation_golden_test(
    name = "drop_receiver_qualifier_none",
    golden_file = "drop_receiver_qualifier_none.golden",
    input_files = ["drop_receiver_qualifier_none.java.txt"],
    transformation = "org.perses.astra.java.DropReceiverQualifierTransformation",
)
