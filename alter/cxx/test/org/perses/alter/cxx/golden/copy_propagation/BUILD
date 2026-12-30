load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "copy_propagation",
    golden_file = "copy_propagation.golden",
    input_files = ["copy_propagation.c"],
    transformation = "org.perses.alter.cxx.CopyPropagationTransformation",
)

alter_transformation_golden_test(
    name = "copy_propagation_none",
    golden_file = "copy_propagation_none.golden",
    input_files = ["copy_propagation_none.c"],
    transformation = "org.perses.alter.cxx.CopyPropagationTransformation",
)
