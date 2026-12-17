load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The Java concrete reducer: the agnostic engine (//astra/reducer) parameterized with the ordered
# list of JDT-based transformations (//astra/java/.../java). Mirrors //astra/cxx/.../astra.
kt_jvm_library(
    name = "astra",
    srcs = [
        "AstraJavaReducer.kt",
        "AstraJavaReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//astra/java/src/org/perses/astra/java",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:language_support",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:reducer",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)
