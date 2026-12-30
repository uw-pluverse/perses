load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_array",
    golden_file = "remove_array.golden",
    input_files = ["remove_array.c"],
    transformation = "org.perses.alter.cxx.RemoveArrayTransformation",
)

alter_transformation_golden_test(
    name = "remove_array_none",
    golden_file = "remove_array_none.golden",
    input_files = ["remove_array_none.c"],
    transformation = "org.perses.alter.cxx.RemoveArrayTransformation",
)
