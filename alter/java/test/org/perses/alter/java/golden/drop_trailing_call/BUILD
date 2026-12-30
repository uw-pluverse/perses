load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "drop_trailing_call",
    golden_file = "drop_trailing_call.golden",
    input_files = ["drop_trailing_call.java.txt"],
    transformation = "org.perses.alter.java.DropTrailingCallTransformation",
)

alter_transformation_golden_test(
    name = "drop_trailing_call_none",
    golden_file = "drop_trailing_call_none.golden",
    input_files = ["drop_trailing_call_none.java.txt"],
    transformation = "org.perses.alter.java.DropTrailingCallTransformation",
)
