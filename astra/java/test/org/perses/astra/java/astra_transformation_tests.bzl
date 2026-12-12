"""Java binding of the shared //astra golden-test macro (see //astra/test:astra_golden_test.bzl)."""

load(
    "//astra/test:astra_golden_test.bzl",
    _astra_transformation_golden_test = "astra_transformation_golden_test",
)

_TOOL = "//astra/java/test/org/perses/astra/java:astra_transformation_command_line"

def astra_transformation_golden_test(name, input_files, golden_file, transformation):
    """Binds the shared golden-test macro to the Java command-line producer; see it for details."""
    _astra_transformation_golden_test(
        name = name,
        input_files = input_files,
        golden_file = golden_file,
        transformation = transformation,
        tool = _TOOL,
    )
