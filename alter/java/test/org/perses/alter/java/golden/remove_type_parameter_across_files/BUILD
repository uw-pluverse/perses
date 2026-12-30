load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_type_parameter_across_files",
    golden_file = "remove_type_parameter_across_files.golden",
    input_files = [
        "RtpBox.java.txt",
        "RtpPair.java.txt",
        "RtpUser.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveTypeParameterAcrossFilesTransformation",
)

alter_transformation_golden_test(
    name = "remove_type_parameter_across_files_none",
    golden_file = "remove_type_parameter_across_files_none.golden",
    input_files = [
        "RtpNoneBox.java.txt",
        "RtpNoneOther.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveTypeParameterAcrossFilesTransformation",
)
