load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# The C/C++ concrete reducer: the agnostic engine (//astra/reducer) parameterized with the ordered
# list of CDT-based transformations (//astra/cxx/.../cxx).
kt_jvm_library(
    name = "astra",
    srcs = [
        "AstraCxxLanguageProfile.kt",
        "AstraCxxReducer.kt",
        "AstraCxxReducerAnnotation.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//astra/cxx/src/org/perses/astra/cxx",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:language_support",
        "//astra/reducer/src/org/perses/reduction/reducer/astra:reducer",
        "//src/org/perses:perses_command_options",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/grammar/cpp:language_kind",
        "//src/org/perses/program:language_kind",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
    ],
)

# Entry-point library for the perses_cxx binary: MainCxx wired to the core Main plus the astra profile.
# Mirrors //src/org/perses:perses_lib (which is just Main.kt + deps). Kept separate from :astra (which
# the unit tests depend on) so only the binary pulls in the full perses_lib.
kt_jvm_library(
    name = "perses_cxx_lib",
    srcs = ["MainCxx.kt"],
    deps = [
        ":astra",
        "//src/org/perses:perses_command_options",
        "//src/org/perses:perses_lib",
        "//src/org/perses/reduction:global_context",
        "//src/org/perses/reduction:reduction_driver",
    ],
)
