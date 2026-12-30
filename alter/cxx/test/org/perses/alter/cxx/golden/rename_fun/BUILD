load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "rename_fun",
    golden_file = "rename_fun.golden",
    input_files = ["rename_fun.c"],
    transformation = "org.perses.alter.cxx.RenameFunTransformation",
)

alter_transformation_golden_test(
    name = "rename_fun_none",
    golden_file = "rename_fun_none.golden",
    input_files = ["rename_fun_none.c"],
    transformation = "org.perses.alter.cxx.RenameFunTransformation",
)
