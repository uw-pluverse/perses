load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "param_to_local",
    golden_file = "param_to_local.golden",
    input_files = ["param_to_local.c"],
    transformation = "org.perses.alter.cxx.ParamToLocalTransformation",
)

alter_transformation_golden_test(
    name = "param_to_local_none",
    golden_file = "param_to_local_none.golden",
    input_files = ["param_to_local_none.c"],
    transformation = "org.perses.alter.cxx.ParamToLocalTransformation",
)

alter_transformation_golden_test(
    name = "param_to_local_knr",
    golden_file = "param_to_local_knr.golden",
    input_files = ["//alter/cxx/test/org/perses/alter/cxx/golden/shared:param_knr.c"],
    transformation = "org.perses.alter.cxx.ParamToLocalTransformation",
)
