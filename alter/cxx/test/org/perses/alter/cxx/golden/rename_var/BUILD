load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "rename_var",
    golden_file = "rename_var.golden",
    input_files = ["rename_var.c"],
    transformation = "org.perses.alter.cxx.RenameVarTransformation",
)

alter_transformation_golden_test(
    name = "rename_var_none",
    golden_file = "rename_var_none.golden",
    input_files = ["rename_var_none.c"],
    transformation = "org.perses.alter.cxx.RenameVarTransformation",
)
