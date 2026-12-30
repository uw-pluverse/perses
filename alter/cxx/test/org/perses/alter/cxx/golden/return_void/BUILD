load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "return_void",
    golden_file = "return_void.golden",
    input_files = ["return_void.c"],
    transformation = "org.perses.alter.cxx.ReturnVoidTransformation",
)

alter_transformation_golden_test(
    name = "return_void_all_void",
    golden_file = "return_void_all_void.golden",
    input_files = ["return_void_all_void.c"],
    transformation = "org.perses.alter.cxx.ReturnVoidTransformation",
)
