load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "drop_trailing_call",
    golden_file = "drop_trailing_call.golden",
    input_files = ["drop_trailing_call.java.txt"],
    transformation = "org.perses.astra.java.DropTrailingCallTransformation",
)

astra_transformation_golden_test(
    name = "drop_trailing_call_none",
    golden_file = "drop_trailing_call_none.golden",
    input_files = ["drop_trailing_call_none.java.txt"],
    transformation = "org.perses.astra.java.DropTrailingCallTransformation",
)
