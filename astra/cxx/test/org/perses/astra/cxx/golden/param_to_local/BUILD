load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "param_to_local",
    golden_file = "param_to_local.golden",
    input_files = ["param_to_local.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_local_none",
    golden_file = "param_to_local_none.golden",
    input_files = ["param_to_local_none.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_local_knr",
    golden_file = "param_to_local_knr.golden",
    input_files = ["//astra/cxx/test/org/perses/astra/cxx/golden/shared:param_knr.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)
