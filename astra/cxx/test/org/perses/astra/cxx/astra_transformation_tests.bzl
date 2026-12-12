"""C/C++ binding of the shared //astra golden-test macro (see //astra/test:astra_golden_test.bzl)."""

load(
    "//astra/test:astra_golden_test.bzl",
    _astra_transformation_golden_test = "astra_transformation_golden_test",
)

def astra_transformation_golden_test(name, input_files, golden_file, transformation):
    """Binds the shared macro to the C/C++ command-line producer; see the shared macro for details."""
    _astra_transformation_golden_test(
        name = name,
        input_files = input_files,
        golden_file = golden_file,
        transformation = transformation,
        tool = "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_command_line",
    )
