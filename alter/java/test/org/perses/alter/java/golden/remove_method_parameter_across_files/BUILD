load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_method_parameter_across_files",
    golden_file = "remove_method_parameter_across_files.golden",
    input_files = [
        "RmpBase.java.txt",
        "RmpSub.java.txt",
        "RmpCaller.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveMethodParameterAcrossFilesTransformation",
)

alter_transformation_golden_test(
    name = "remove_method_parameter_across_files_none",
    golden_file = "remove_method_parameter_across_files_none.golden",
    input_files = [
        "RmpNoneA.java.txt",
        "RmpNoneB.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveMethodParameterAcrossFilesTransformation",
)
