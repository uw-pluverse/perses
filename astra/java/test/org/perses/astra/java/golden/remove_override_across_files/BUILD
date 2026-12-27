load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_override_across_files",
    golden_file = "remove_override_across_files.golden",
    input_files = [
        "RoafBase.java.txt",
        "RoafSub.java.txt",
        "RoafSub2.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveOverrideAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_override_across_files_none",
    golden_file = "remove_override_across_files_none.golden",
    input_files = [
        "RoafNoneA.java.txt",
        "RoafNoneB.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveOverrideAcrossFilesTransformation",
)
