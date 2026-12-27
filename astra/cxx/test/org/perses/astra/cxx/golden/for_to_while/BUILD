load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "for_to_while",
    golden_file = "for_to_while.golden",
    input_files = ["for_to_while.c"],
    transformation = "org.perses.astra.cxx.ForToWhileTransformation",
)

astra_transformation_golden_test(
    name = "for_to_while_none",
    golden_file = "for_to_while_none.golden",
    input_files = ["for_to_while_none.c"],
    transformation = "org.perses.astra.cxx.ForToWhileTransformation",
)
