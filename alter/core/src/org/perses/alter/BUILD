load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# Language-agnostic core: the (single- and multi-file) transformation contracts and text-replacement
# primitives. This target must never depend on a language-specific parser (e.g. CDT).
kt_jvm_library(
    name = "core",
    srcs = [
        "AbstractAstTransformation.kt",
        "AbstractCrossFileAstTransformation.kt",
        "FileBasedProgramTransformation.kt",
        "Transformation.kt",
    ],
    deps = [
        "//:guava",
        "//src/org/perses/program",
        "//src/org/perses/reduction/crossfile:crossfile_transformation",
    ],
)
