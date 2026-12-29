load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "global_to_local",
    golden_file = "global_to_local.golden",
    input_files = ["global_to_local.c"],
    transformation = "org.perses.astra.cxx.GlobalToLocalTransformation",
)

astra_transformation_golden_test(
    name = "global_to_local_none",
    golden_file = "global_to_local_none.golden",
    input_files = ["global_to_local_none.c"],
    transformation = "org.perses.astra.cxx.GlobalToLocalTransformation",
)
