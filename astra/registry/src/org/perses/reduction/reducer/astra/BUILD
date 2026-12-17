load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

kt_jvm_library(
    name = "registry",
    srcs = ["AstraRegistry.kt"],
    deps = [
        "//:guava",
        "//astra/cxx/src/org/perses/reduction/reducer/astra",
        "//astra/java/src/org/perses/astra/java",
        "//astra/java/src/org/perses/reduction/reducer/astra",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:language_support",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/grammar/cpp:language_kind",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program:language_kind",
        "//src/org/perses/reduction/crossfile:crossfile_transformation",
    ],
)
