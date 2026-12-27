load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "fold_builtin_sizeof",
    golden_file = "fold_builtin_sizeof.golden",
    input_files = ["fold_builtin_sizeof.c"],
    transformation = "org.perses.astra.cxx.FoldBuiltinSizeofTransformation",
)

astra_transformation_golden_test(
    name = "fold_builtin_sizeof_none",
    golden_file = "fold_builtin_sizeof_none.golden",
    input_files = ["fold_builtin_sizeof_none.c"],
    transformation = "org.perses.astra.cxx.FoldBuiltinSizeofTransformation",
)
