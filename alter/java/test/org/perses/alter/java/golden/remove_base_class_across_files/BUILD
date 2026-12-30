load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_base_class_across_files",
    golden_file = "remove_base_class_across_files.golden",
    input_files = [
        "RbcBase.java.txt",
        "RbcSub.java.txt",
        "RbcSub2.java.txt",
        "RbcEmptyBase.java.txt",
        "RbcEmptySub.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveBaseClassAcrossFilesTransformation",
)

alter_transformation_golden_test(
    name = "remove_base_class_across_files_none",
    golden_file = "remove_base_class_across_files_none.golden",
    input_files = [
        "RbcNoneA.java.txt",
        "RbcNoneB.java.txt",
    ],
    transformation = "org.perses.alter.java.RemoveBaseClassAcrossFilesTransformation",
)
