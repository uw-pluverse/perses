"""Java binding of the shared //alter golden-test macro (see //alter/test:alter_golden_test.bzl)."""

load(
    "//alter/test:alter_golden_test.bzl",
    _alter_transformation_golden_test = "alter_transformation_golden_test",
)

_TOOL = "//alter/java/test/org/perses/alter/java:alter_transformation_command_line"

def alter_transformation_golden_test(name, input_files, golden_file, transformation):
    """Binds the shared golden-test macro to the Java command-line producer; see it for details."""
    _alter_transformation_golden_test(
        name = name,
        input_files = input_files,
        golden_file = golden_file,
        transformation = transformation,
        tool = _TOOL,
    )
