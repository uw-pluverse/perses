"""Shared golden-test macro for //astra language transformations.

The substantive logic (run a transformation's command-line producer, golden-compare its variants)
lives here once; each language module (//astra/cxx, //astra/java) provides a thin wrapper that binds
`tool` to its own `astra_transformation_command_line` binary, keeping the per-test call sites
tool-agnostic.
"""

load("@rules_java//java:defs.bzl", "java_binary")
load("//test:test.bzl", "golden_test")

def astra_transformation_command_line_binary(language):
    """Declares the language's `astra_transformation_command_line` producer binary.

    It is the shared, language-agnostic driver plus this language's transformations, which the driver
    loads by reflection and therefore must be on the runtime classpath. `language` is "java" or "cxx".
    """
    java_binary(
        name = "astra_transformation_command_line",
        main_class = "org.perses.astra.test.AstraTransformationCommandLine",
        runtime_deps = [
            "//astra/test/org/perses/astra/test:AstraTransformationCommandLine",
            "//astra/{lang}/src/org/perses/astra/{lang}".format(lang = language),
        ],
    )

def astra_transformation_golden_test(
        name,
        input_files,
        golden_file,
        transformation,
        tool):
    """Runs one //astra transformation over `input_files` and golden-compares the produced variants.

    Handles both per-file and cross-file transformations uniformly: each file is passed as its own
    `--input`, and the producer (`tool`) dispatches on the transformation's interface (a per-file
    transformation requires a single file; a cross-file one takes the whole set and flattens each
    variant set into one document -- see `AstraTransformationCommandLine`). The generic `golden_test`
    then diffs the output against `golden_file` and provides a `<name>_update` regeneration target.
    Because a transformation enumerates a conceptual superset of CReduce's opportunities, capturing
    the full variant list in the golden makes any dropped opportunity show up as a diff.

    Args:
      name: test target name.
      input_files: the source file(s) the transformation runs on. A per-file transformation takes a
        one-element list; a cross-file one takes the whole set (order is irrelevant -- the producer
        sorts by base name).
      golden_file: the expected serialized variant list.
      transformation: fully-qualified class name of the transformation.
      tool: label of the language's astra_transformation_command_line producer binary.
    """
    output_file = name + "_output.txt"
    cmd = [
        "$(location %s)" % tool,
    ] + ["--input $(location %s)" % f for f in input_files] + [
        "--output $(location %s)" % output_file,
        "--transformation %s" % transformation,
    ]

    native.genrule(
        name = "%s_gen_output" % name,
        outs = [output_file],
        srcs = input_files,
        tools = [tool],
        cmd = " ".join(cmd),
    )

    golden_test(
        name = name,
        test_file = output_file,
        golden_file = golden_file,
    )
