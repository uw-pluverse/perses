load("@io_bazel_rules_kotlin//kotlin:core.bzl", "define_kt_toolchain", "kt_kotlinc_options")
load("@rules_java//java:defs.bzl", "java_binary", "java_library")
load("//test:test.bzl", "golden_test")

package(
    default_visibility = ["//visibility:public"],
)

alias(
    name = "antlr_tool",
    actual = "@maven//:org_antlr_antlr4",
)

alias(
    name = "antlr_runtime",
    actual = "@maven//:org_antlr_antlr4_runtime",
)

alias(
    name = "jgrapht",
    actual = "@maven//:org_jgrapht_jgrapht_core",
)

java_library(
    name = "asm",
    exports = [
        "@maven//:org_ow2_asm_asm",
        "@maven//:org_ow2_asm_asm_commons",
        "@maven//:org_ow2_asm_asm_util",
    ],
)

java_library(
    name = "kotlin_stdib",
    exports = [
        "@maven//:org_jetbrains_kotlin_kotlin_reflect",
        "@maven//:org_jetbrains_kotlin_kotlin_stdlib_jdk8",
    ],
)

java_library(
    name = "lsp4j",
    exports = [
        "@maven//:org_eclipse_lsp4j_org_eclipse_lsp4j",
        "@maven//:org_eclipse_lsp4j_org_eclipse_lsp4j_jsonrpc",
    ],
)

java_library(
    name = "arrow_kt",
    exports = [
        "@maven//:io_arrow_kt_arrow_core",
        "@maven//:io_arrow_kt_arrow_fx_coroutines",
    ],
)

java_library(
    name = "langchain4j",
    exports = [
        "@maven//:dev_langchain4j_langchain4j",
        "@maven//:dev_langchain4j_langchain4j_anthropic",
        "@maven//:dev_langchain4j_langchain4j_core",
        "@maven//:dev_langchain4j_langchain4j_google_ai_gemini",
    ],
)

alias(
    name = "fastutil",
    actual = "@maven//:it_unimi_dsi_fastutil",
)

java_binary(
    name = "ktlint",
    main_class = "com.pinterest.ktlint.Main",
    runtime_deps = [
        "@maven//:com_pinterest_ktlint_ktlint_cli",
    ],
)

java_binary(
    name = "google_java_format",
    main_class = "com.google.googlejavaformat.java.Main",
    runtime_deps = [
        "@maven//:com_google_googlejavaformat_google_java_format",
    ],
)

java_binary(
    name = "detekt",
    main_class = "io.gitlab.arturbosch.detekt.cli.Main",
    runtime_deps = [
        "@maven//:io_gitlab_arturbosch_detekt_detekt_cli",
    ],
)

alias(
    name = "guava",
    actual = "@maven//:com_google_guava_guava",
)

alias(
    name = "flogger",
    actual = "//src/org/perses/util:flogger_kt_exts",
)

java_library(
    name = "jackson",
    exports = [
        "@maven//:com_fasterxml_jackson_core_jackson_annotations",
        "@maven//:com_fasterxml_jackson_core_jackson_core",
        "@maven//:com_fasterxml_jackson_core_jackson_databind",
        "@maven//:com_fasterxml_jackson_dataformat_jackson_dataformat_csv",
        "@maven//:com_fasterxml_jackson_dataformat_jackson_dataformat_yaml",
        "@maven//:com_fasterxml_jackson_datatype_jackson_datatype_guava",
        "@maven//:com_fasterxml_jackson_module_jackson_module_kotlin",
    ],
)

alias(
    name = "netty",
    actual = "@maven//:io_netty_netty_all",
)

alias(
    name = "jcommander",
    actual = "@maven//:org_jcommander_jcommander",
)

java_library(
    name = "truth",
    exports = [
        "//src/org/perses/util:truth_extension",
        "@maven//:com_google_truth_truth",
        "@maven//:com_googlecode_java_diff_utils_diffutils",
    ],
)

java_library(
    name = "gumtree",
    exports = [
        "@maven//:com_github_gumtreediff_core",
    ],
)

# https://bazelbuild.github.io/rules_kotlin/kotlin#kt_kotlinc_options
kt_kotlinc_options(
    name = "perses_kotlinc_options",
    warn = "error",  # Any warning should be fixed for compilation.
    x_consistent_data_class_copy_visibility = True,
    x_no_call_assertions = True,
    x_no_param_assertions = True,
    x_no_receiver_assertions = True,
    x_optin = [
        "kotlin.io.path.ExperimentalPathApi",
    ],
)

define_kt_toolchain(
    name = "kotlin_toolchain",
    api_version = "2.1",
    jvm_target = "1.8",
    kotlinc_options = ":perses_kotlinc_options",
    language_version = "2.1",
)

exports_files([
    "README.md",
    "THIRD_PARTY_LICENSES",
])

golden_test(
    name = "readme_golden_test",
    golden_file = "README.md",
    test_file = "//readme_generator:readme",
)
