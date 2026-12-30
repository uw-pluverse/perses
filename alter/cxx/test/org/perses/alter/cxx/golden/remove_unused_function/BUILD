load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "remove_unused_function",
    golden_file = "remove_unused_function.golden",
    input_files = ["remove_unused_function.c"],
    transformation = "org.perses.alter.cxx.RemoveUnusedFunctionTransformation",
)
