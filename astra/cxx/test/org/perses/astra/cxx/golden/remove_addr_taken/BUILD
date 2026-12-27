load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_addr_taken",
    golden_file = "remove_addr_taken.golden",
    input_files = ["remove_addr_taken.c"],
    transformation = "org.perses.astra.cxx.RemoveAddrTakenTransformation",
)

astra_transformation_golden_test(
    name = "remove_addr_taken_none",
    golden_file = "remove_addr_taken_none.golden",
    input_files = ["remove_addr_taken_none.c"],
    transformation = "org.perses.astra.cxx.RemoveAddrTakenTransformation",
)
