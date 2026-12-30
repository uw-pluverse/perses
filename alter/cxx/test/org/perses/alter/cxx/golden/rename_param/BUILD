load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "rename_param",
    golden_file = "rename_param.golden",
    input_files = ["rename_param.c"],
    transformation = "org.perses.alter.cxx.RenameParamTransformation",
)

alter_transformation_golden_test(
    name = "rename_param_none",
    golden_file = "rename_param_none.golden",
    input_files = ["rename_param_none.c"],
    transformation = "org.perses.alter.cxx.RenameParamTransformation",
)
