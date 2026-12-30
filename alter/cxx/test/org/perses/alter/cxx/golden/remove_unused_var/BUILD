load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_unused_var",
    golden_file = "remove_unused_var.golden",
    input_files = ["remove_unused_var.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedVarTransformation",
)

alter_transformation_golden_test(
    name = "remove_unused_var_struct",
    golden_file = "remove_unused_var_struct.golden",
    input_files = ["remove_unused_var_struct.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedVarTransformation",
)

alter_transformation_golden_test(
    name = "remove_unused_var_all_used",
    golden_file = "remove_unused_var_all_used.golden",
    input_files = ["remove_unused_var_all_used.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedVarTransformation",
)
