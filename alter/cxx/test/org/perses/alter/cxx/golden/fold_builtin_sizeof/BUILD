load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "fold_builtin_sizeof",
    golden_file = "fold_builtin_sizeof.golden",
    input_files = ["fold_builtin_sizeof.c"],
    transformation = "org.perses.alter.cxx.FoldBuiltinSizeofTransformation",
)

alter_transformation_golden_test(
    name = "fold_builtin_sizeof_none",
    golden_file = "fold_builtin_sizeof_none.golden",
    input_files = ["fold_builtin_sizeof_none.c"],
    transformation = "org.perses.alter.cxx.FoldBuiltinSizeofTransformation",
)
