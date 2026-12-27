load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "local_to_global",
    golden_file = "local_to_global.golden",
    input_files = ["local_to_global.c"],
    transformation = "org.perses.astra.cxx.LocalToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "local_to_global_none",
    golden_file = "local_to_global_none.golden",
    input_files = ["local_to_global_none.c"],
    transformation = "org.perses.astra.cxx.LocalToGlobalTransformation",
)
