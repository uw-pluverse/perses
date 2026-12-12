load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

# Lives under //astra (not //test) because it depends on the astra java transformations,
# which are not part of the public source tree.
kt_jvm_test(
    name = "RemoveOverrideAcrossFilesFunctionalTest",
    srcs = ["RemoveOverrideAcrossFilesFunctionalTest.kt"],
    test_class = "org.perses.reduction.crossfile.RemoveOverrideAcrossFilesFunctionalTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/reduction/crossfile:crossfile_reduction_driver",
        "//test/org/perses/reduction/crossfile:crossfile_test_data",
        "//test/org/perses/reduction/io:AbstractReductionTestData",
    ],
)
