load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

package(default_visibility = ["//visibility:public"])

kt_jvm_test(
    name = "TransformationTest",
    srcs = ["TransformationTest.kt"],
    test_class = "org.perses.alter.TransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/core/src/org/perses/alter:core",
    ],
)

kt_jvm_test(
    name = "CrossFileAstTransformationTest",
    srcs = ["CrossFileAstTransformationTest.kt"],
    test_class = "org.perses.alter.CrossFileAstTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/core/src/org/perses/alter:core",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)
