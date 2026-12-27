load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "copy_propagation",
    golden_file = "copy_propagation.golden",
    input_files = ["copy_propagation.c"],
    transformation = "org.perses.astra.cxx.CopyPropagationTransformation",
)

astra_transformation_golden_test(
    name = "copy_propagation_none",
    golden_file = "copy_propagation_none.golden",
    input_files = ["copy_propagation_none.c"],
    transformation = "org.perses.astra.cxx.CopyPropagationTransformation",
)
