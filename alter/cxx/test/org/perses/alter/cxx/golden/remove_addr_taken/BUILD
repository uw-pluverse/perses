load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_addr_taken",
    golden_file = "remove_addr_taken.golden",
    input_files = ["remove_addr_taken.c"],
    transformation = "org.perses.alter.cxx.RemoveAddrTakenTransformation",
)

alter_transformation_golden_test(
    name = "remove_addr_taken_none",
    golden_file = "remove_addr_taken_none.golden",
    input_files = ["remove_addr_taken_none.c"],
    transformation = "org.perses.alter.cxx.RemoveAddrTakenTransformation",
)
