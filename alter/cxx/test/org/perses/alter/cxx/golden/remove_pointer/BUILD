load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_pointer",
    golden_file = "remove_pointer.golden",
    input_files = ["remove_pointer.c"],
    transformation = "org.perses.alter.cxx.RemovePointerTransformation",
)

alter_transformation_golden_test(
    name = "remove_pointer_none",
    golden_file = "remove_pointer_none.golden",
    input_files = ["remove_pointer_none.c"],
    transformation = "org.perses.alter.cxx.RemovePointerTransformation",
)
