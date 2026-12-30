load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "move_type_to_referencing_file",
    golden_file = "move_type_to_referencing_file.golden",
    input_files = [
        "MttrfHelper.java.txt",
        "MttrfUser.java.txt",
    ],
    transformation = "org.perses.alter.java.MoveTypeToReferencingFileTransformation",
)

alter_transformation_golden_test(
    name = "move_type_to_referencing_file_none",
    golden_file = "move_type_to_referencing_file_none.golden",
    input_files = [
        "MttrfPublic.java.txt",
        "MttrfPublicUser.java.txt",
    ],
    transformation = "org.perses.alter.java.MoveTypeToReferencingFileTransformation",
)
