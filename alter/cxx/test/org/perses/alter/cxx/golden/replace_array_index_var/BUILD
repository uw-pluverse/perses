load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_array_index_var",
    golden_file = "replace_array_index_var.golden",
    input_files = ["replace_array_index_var.c"],
    transformation = "org.perses.alter.cxx.ReplaceArrayIndexVarTransformation",
)

alter_transformation_golden_test(
    name = "replace_array_index_var_none",
    golden_file = "replace_array_index_var_none.golden",
    input_files = ["replace_array_index_var_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceArrayIndexVarTransformation",
)
