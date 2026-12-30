load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

kt_jvm_library(
    name = "registry",
    srcs = ["AlterRegistry.kt"],
    deps = [
        "//:guava",
        "//alter/cxx/src/org/perses/reduction/reducer/alter",
        "//alter/java/src/org/perses/alter/java",
        "//alter/java/src/org/perses/reduction/reducer/alter",
        "//alter/reducer/src/org/perses/reduction/reducer/alter:language_support",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/grammar/cpp:language_kind",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program:language_kind",
        "//src/org/perses/reduction/crossfile:crossfile_transformation",
    ],
)
