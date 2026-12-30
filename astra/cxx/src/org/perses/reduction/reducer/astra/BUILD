load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The C/C++ concrete reducer: the agnostic engine (//astra/reducer) parameterized with the ordered
# list of CDT-based transformations (//astra/cxx/.../cxx).
kt_jvm_library(
    name = "astra",
    srcs = [
        "AstraCxxReducer.kt",
        "AstraCxxReducerAnnotation.kt",
        "CxxIdentifierReplacementReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//astra/cxx/src/org/perses/astra/cxx",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:language_support",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:reducer",
        "//src/org/perses/grammar/cpp:language_kind",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)
