load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The Java concrete reducer: the agnostic engine (//astra/reducer) parameterized with the ordered
# list of JDT-based transformations (//astra/java/.../java). Mirrors //astra/cxx/.../astra.
kt_jvm_library(
    name = "astra",
    srcs = [
        "AstraJavaLanguageProfile.kt",
        "AstraJavaReducer.kt",
        "AstraJavaReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//astra/java/src/org/perses/astra/java",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:language_support",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:reducer",
        "//src/org/perses:perses_command_options",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program:language_kind",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)

# Entry-point library for the perses_java binary: MainJava wired to the core Main plus the astra
# profile. Mirrors //astra/cxx/.../perses_cxx_lib. Kept separate from :astra (which the unit tests
# depend on) so only the binary pulls in the full perses_lib.
kt_jvm_library(
    name = "perses_java_lib",
    srcs = ["MainJava.kt"],
    deps = [
        ":astra",
        "//src/org/perses:perses_command_options",
        "//src/org/perses:perses_lib",
        "//src/org/perses/reduction:global_context",
        "//src/org/perses/reduction:reduction_driver",
    ],
)
