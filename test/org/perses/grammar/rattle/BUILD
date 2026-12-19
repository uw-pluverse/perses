load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")
load("//test:test.bzl", "cross_folder_golden_test")

cross_folder_golden_test(
    name = "test_pnf_rattle_grammar",
    golden_file = "golden_pnf_rattle.g4",
    test_file_in_other_folders = "//src/org/perses/grammar/rattle:normalize_rattle_to_pnf",
)

kt_jvm_test(
    name = "PnfRattleParserFacadeTest",
    srcs = [
        "PnfRattleParserFacadeTest.kt",
    ],
    deps = [
        "//:antlr_runtime",
        "//:guava",
        "//:truth",
        "//src/org/perses/antlr:util",
        "//src/org/perses/grammar:antlr_exception_strategy",
        "//src/org/perses/grammar:parser_facade_interface",
        "//src/org/perses/grammar/rattle:parser_facade",
        "//src/org/perses/grammar/rattle:rattle_lexer",
        "//test/org/perses:test_util",
    ],
)
