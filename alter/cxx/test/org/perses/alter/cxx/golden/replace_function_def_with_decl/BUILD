load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_function_def_with_decl",
    golden_file = "replace_function_def_with_decl.golden",
    input_files = ["replace_function_def_with_decl.c"],
    transformation = "org.perses.alter.cxx.ReplaceFunctionDefWithDeclTransformation",
)
