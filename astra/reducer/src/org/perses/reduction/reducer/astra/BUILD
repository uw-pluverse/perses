load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

# Language-agnostic reduction engine. Depends only on the agnostic transformation contract
# (//astra/core) and the perses reduction framework -- never on a language-specific module.
kt_jvm_library(
    name = "reducer",
    srcs = [
        "AbstractAstraReducer.kt",
        "AbstractTransformationBasedReducer.kt",
        "SingleEditAstraReducer.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//src/org/perses/grammar:parser_facade_interface",
        "//src/org/perses/grammar/onetoken:parser_facade",
        "//src/org/perses/reduction:abstract_reducer",
        "//src/org/perses/reduction:reducer_context_interface",
        "//src/org/perses/spartree",
        "//src/org/perses/spartree:spar_tree_parser_utility",
        "//src/org/perses/util",
        "//src/org/perses/util:file_name_content_pair",
    ],
)

# Language-agnostic base for a language's astra reducer annotation. A language module subclasses it
# with its own reducer; this target never depends on a language-specific module.
kt_jvm_library(
    name = "language_support",
    srcs = ["AbstractAstraReducerAnnotation.kt"],
    deps = ["//src/org/perses/reduction:abstract_reducer"],
)
