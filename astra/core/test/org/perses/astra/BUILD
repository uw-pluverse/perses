load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

package(default_visibility = ["//visibility:public"])

kt_jvm_test(
    name = "TransformationTest",
    srcs = ["TransformationTest.kt"],
    test_class = "org.perses.astra.TransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/core/src/org/perses/astra:core",
    ],
)

kt_jvm_test(
    name = "CrossFileAstTransformationTest",
    srcs = ["CrossFileAstTransformationTest.kt"],
    test_class = "org.perses.astra.CrossFileAstTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/core/src/org/perses/astra:core",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)
