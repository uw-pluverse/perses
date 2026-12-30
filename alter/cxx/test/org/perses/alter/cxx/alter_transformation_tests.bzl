"""C/C++ binding of the shared //alter golden-test macro (see //alter/test:alter_golden_test.bzl)."""

load(
    "//alter/test:alter_golden_test.bzl",
    _alter_transformation_golden_test = "alter_transformation_golden_test",
)

def alter_transformation_golden_test(name, input_files, golden_file, transformation):
    """Binds the shared macro to the C/C++ command-line producer; see the shared macro for details."""
    _alter_transformation_golden_test(
        name = name,
        input_files = input_files,
        golden_file = golden_file,
        transformation = transformation,
        tool = "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_command_line",
    )
