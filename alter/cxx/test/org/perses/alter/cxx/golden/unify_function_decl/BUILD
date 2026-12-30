load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "unify_function_decl",
    golden_file = "unify_function_decl.golden",
    input_files = ["unify_function_decl.c"],
    transformation = "org.perses.alter.cxx.UnifyFunctionDeclTransformation",
)

alter_transformation_golden_test(
    name = "unify_function_decl_none",
    golden_file = "unify_function_decl_none.golden",
    input_files = ["unify_function_decl_none.c"],
    transformation = "org.perses.alter.cxx.UnifyFunctionDeclTransformation",
)
