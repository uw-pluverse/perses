load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_override_across_files",
    golden_file = "remove_override_across_files.golden",
    input_files = [
        "RoafBase.java.txt",
        "RoafSub.java.txt",
        "RoafSub2.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveOverrideAcrossFilesTransformation",
)

alter_transformation_golden_test(
    name = "remove_override_across_files_none",
    golden_file = "remove_override_across_files_none.golden",
    input_files = [
        "RoafNoneA.java.txt",
        "RoafNoneB.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveOverrideAcrossFilesTransformation",
)
