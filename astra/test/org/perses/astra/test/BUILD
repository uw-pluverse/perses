load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The language-agnostic golden-test producer, shared by every language's
# astra_transformation_command_line binary (which adds its own transformations on the runtime path).
kt_jvm_library(
    name = "AstraTransformationCommandLine",
    srcs = ["AstraTransformationCommandLine.kt"],
    deps = [
        "//:guava",
        "//:jcommander",
        "//astra/core/src/org/perses/astra:core",
        "//src/org/perses/program",
        "//src/org/perses/reduction/crossfile:crossfile_transformation",
        "//src/org/perses/util",
        "//src/org/perses/util:perses_diffutil",
        "//src/org/perses/util/cmd",
    ],
)
