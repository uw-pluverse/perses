load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "param_to_global",
    golden_file = "param_to_global.golden",
    input_files = ["param_to_global.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_global_none",
    golden_file = "param_to_global_none.golden",
    input_files = ["param_to_global_none.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_global_knr",
    golden_file = "param_to_global_knr.golden",
    input_files = ["//astra/cxx/test/org/perses/astra/cxx/golden/shared:param_knr.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)
