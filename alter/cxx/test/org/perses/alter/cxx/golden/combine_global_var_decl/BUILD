load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "combine_global_var",
    golden_file = "combine_global_var.golden",
    input_files = ["combine_global_var.c"],
    transformation = "org.perses.alter.cxx.CombineGlobalVarDeclTransformation",
)

alter_transformation_golden_test(
    name = "combine_global_var_none",
    golden_file = "combine_global_var_none.golden",
    input_files = ["combine_global_var_none.c"],
    transformation = "org.perses.alter.cxx.CombineGlobalVarDeclTransformation",
)
