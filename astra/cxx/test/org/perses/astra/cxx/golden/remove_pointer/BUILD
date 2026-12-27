load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_pointer",
    golden_file = "remove_pointer.golden",
    input_files = ["remove_pointer.c"],
    transformation = "org.perses.astra.cxx.RemovePointerTransformation",
)

astra_transformation_golden_test(
    name = "remove_pointer_none",
    golden_file = "remove_pointer_none.golden",
    input_files = ["remove_pointer_none.c"],
    transformation = "org.perses.astra.cxx.RemovePointerTransformation",
)
