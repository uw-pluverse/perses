load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_type_parameter_across_files",
    golden_file = "remove_type_parameter_across_files.golden",
    input_files = [
        "RtpBox.java.txt",
        "RtpPair.java.txt",
        "RtpUser.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter_across_files_none",
    golden_file = "remove_type_parameter_across_files_none.golden",
    input_files = [
        "RtpNoneBox.java.txt",
        "RtpNoneOther.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformation",
)
