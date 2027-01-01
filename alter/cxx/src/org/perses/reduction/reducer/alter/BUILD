load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The C/C++ concrete reducer: the agnostic engine (//alter/reducer) parameterized with the ordered
# list of CDT-based transformations (//alter/cxx/.../cxx).
kt_jvm_library(
    name = "alter",
    srcs = [
        "AlterCxxFinishingReducerAnnotation.kt",
        "AlterCxxReducer.kt",
        "AlterCxxReducerAnnotation.kt",
        "CxxIdentifierReplacementReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//alter/core/src/org/perses/alter:core",
        "//alter/cxx/src/org/perses/alter/cxx",
        "//alter/reducer/src/org/perses/reduction/reducer/alter:language_support",
        "//alter/reducer/src/org/perses/reduction/reducer/alter:reducer",
        "//src/org/perses/grammar/cpp:language_kind",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)
