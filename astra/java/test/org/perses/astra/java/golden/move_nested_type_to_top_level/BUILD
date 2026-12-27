load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "move_nested_type_to_top_level",
    golden_file = "move_nested_type_to_top_level.golden",
    input_files = ["move_nested_type_to_top_level.java.txt"],
    transformation = "org.perses.astra.java.MoveNestedTypeToTopLevelTransformation",
)

astra_transformation_golden_test(
    name = "move_nested_type_to_top_level_none",
    golden_file = "move_nested_type_to_top_level_none.golden",
    input_files = ["move_nested_type_to_top_level_none.java.txt"],
    transformation = "org.perses.astra.java.MoveNestedTypeToTopLevelTransformation",
)
