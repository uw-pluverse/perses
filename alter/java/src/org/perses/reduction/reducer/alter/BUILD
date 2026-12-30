load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The Java concrete reducer: the agnostic engine (//alter/reducer) parameterized with the ordered
# list of JDT-based transformations (//alter/java/.../java). Mirrors //alter/cxx/.../alter.
kt_jvm_library(
    name = "alter",
    srcs = [
        "AlterJavaReducer.kt",
        "AlterJavaReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//alter/core/src/org/perses/alter:core",
        "//alter/java/src/org/perses/alter/java",
        "//alter/reducer/src/org/perses/reduction/reducer/alter:language_support",
        "//alter/reducer/src/org/perses/reduction/reducer/alter:reducer",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)
