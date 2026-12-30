load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "global_to_local",
    golden_file = "global_to_local.golden",
    input_files = ["global_to_local.c"],
    transformation = "org.perses.alter.cxx.GlobalToLocalTransformation",
)

alter_transformation_golden_test(
    name = "global_to_local_none",
    golden_file = "global_to_local_none.golden",
    input_files = ["global_to_local_none.c"],
    transformation = "org.perses.alter.cxx.GlobalToLocalTransformation",
)
