load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "local_to_global",
    golden_file = "local_to_global.golden",
    input_files = ["local_to_global.c"],
    transformation = "org.perses.alter.cxx.LocalToGlobalTransformation",
)

alter_transformation_golden_test(
    name = "local_to_global_none",
    golden_file = "local_to_global_none.golden",
    input_files = ["local_to_global_none.c"],
    transformation = "org.perses.alter.cxx.LocalToGlobalTransformation",
)
