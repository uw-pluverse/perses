load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "return_void",
    golden_file = "return_void.golden",
    input_files = ["return_void.c"],
    transformation = "org.perses.astra.cxx.ReturnVoidTransformation",
)

astra_transformation_golden_test(
    name = "return_void_all_void",
    golden_file = "return_void_all_void.golden",
    input_files = ["return_void_all_void.c"],
    transformation = "org.perses.astra.cxx.ReturnVoidTransformation",
)
