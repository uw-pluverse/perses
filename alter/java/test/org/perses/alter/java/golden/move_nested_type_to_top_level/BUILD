load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "move_nested_type_to_top_level",
    golden_file = "move_nested_type_to_top_level.golden",
    input_files = ["move_nested_type_to_top_level.java.txt"],
    transformation = "org.perses.alter.java.MoveNestedTypeToTopLevelTransformation",
)

alter_transformation_golden_test(
    name = "move_nested_type_to_top_level_none",
    golden_file = "move_nested_type_to_top_level_none.golden",
    input_files = ["move_nested_type_to_top_level_none.java.txt"],
    transformation = "org.perses.alter.java.MoveNestedTypeToTopLevelTransformation",
)
