load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")
load("//antlropt/src/org/perses/antlr/pnf:pnf.bzl", "pnf_convert")
load(
    "//src/org/perses/grammar:antlr_util.bzl",
    "antlr_codegen_lexer",
    "antlr_codegen_parser",
)

package(default_visibility = [
    "//visibility:public",
])

# The lexer's predicates decide where AnTT text starts; see RattleLexerBase.java.txt.
genrule(
    name = "gen_RattleLexerBase",
    srcs = ["RattleLexerBase.java.txt"],
    outs = ["RattleLexerBase.java"],
    cmd = "cat <( echo 'package org.perses.grammar.rattle;' ) $< > $@",
)

antlr_codegen_lexer(
    name = "rattle_lexer",
    additional_source_files = [
        "RattleLexerBase.java",
    ],
    java_pkg_name = "org.perses.grammar.rattle",
    lexer_grammar_file = "RattleLexer.g4",
    lexer_java_file_name = "RattleLexer.java",
)

pnf_convert(
    name = "normalize_rattle_to_pnf",
    src = "RattleParser.g4",
    out = "PnfRattleParser.g4",
    lexer_grammar = "RattleLexer.g4",
    start_rule_name = "file",
)

antlr_codegen_parser(
    name = "orig_rattle_parser",
    java_pkg_name = "org.perses.grammar.rattle",
    lexer_grammar_file = "RattleLexer.g4",
    parser_grammar_file = "RattleParser.g4",
    parser_java_file_name = "RattleParser.java",
)

antlr_codegen_parser(
    name = "pnf_rattle_parser",
    java_pkg_name = "org.perses.grammar.rattle",
    lexer_grammar_file = "RattleLexer.g4",
    parser_grammar_file = "PnfRattleParser.g4",
    parser_java_file_name = "PnfRattleParser.java",
)

kt_jvm_library(
    name = "parser_facade",
    srcs = ["PnfRattleParserFacade.kt"],
    deps = [
        ":language_kind",
        ":orig_rattle_parser",
        ":pnf_rattle_parser",
        ":rattle_lexer",
        "//:antlr_runtime",
        "//:flogger",
        "//:guava",
        "//src/org/perses/antlr:parse_tree_with_parser",
        "//src/org/perses/grammar:parser_facade_interface",
        "//src/org/perses/program:language_kind",
    ],
)

kt_jvm_library(
    name = "language_kind",
    srcs = ["LanguageRattle.kt"],
    deps = [
        "//src/org/perses/program:language_kind",
    ],
)

filegroup(
    name = "grammar_files",
    srcs = [
        "RattleLexer.g4",
        "RattleParser.g4",
    ],
)
