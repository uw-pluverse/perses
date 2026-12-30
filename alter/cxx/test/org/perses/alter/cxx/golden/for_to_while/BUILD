load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "for_to_while",
    golden_file = "for_to_while.golden",
    input_files = ["for_to_while.c"],
    transformation = "org.perses.alter.cxx.ForToWhileTransformation",
)

alter_transformation_golden_test(
    name = "for_to_while_none",
    golden_file = "for_to_while_none.golden",
    input_files = ["for_to_while_none.c"],
    transformation = "org.perses.alter.cxx.ForToWhileTransformation",
)
