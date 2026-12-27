load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "move_type_to_referencing_file",
    golden_file = "move_type_to_referencing_file.golden",
    input_files = [
        "MttrfHelper.java.txt",
        "MttrfUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeToReferencingFileTransformation",
)

astra_transformation_golden_test(
    name = "move_type_to_referencing_file_none",
    golden_file = "move_type_to_referencing_file_none.golden",
    input_files = [
        "MttrfPublic.java.txt",
        "MttrfPublicUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeToReferencingFileTransformation",
)
