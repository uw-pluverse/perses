load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "rename_param",
    golden_file = "rename_param.golden",
    input_files = ["rename_param.c"],
    transformation = "org.perses.astra.cxx.RenameParamTransformation",
)

astra_transformation_golden_test(
    name = "rename_param_none",
    golden_file = "rename_param_none.golden",
    input_files = ["rename_param_none.c"],
    transformation = "org.perses.astra.cxx.RenameParamTransformation",
)
