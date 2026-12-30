load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simplify_struct",
    golden_file = "simplify_struct.golden",
    input_files = ["simplify_struct.c"],
    transformation = "org.perses.alter.cxx.SimplifyStructTransformation",
)

alter_transformation_golden_test(
    name = "simplify_struct_scalar",
    golden_file = "simplify_struct_scalar.golden",
    input_files = ["simplify_struct_scalar.c"],
    transformation = "org.perses.alter.cxx.SimplifyStructTransformation",
)

alter_transformation_golden_test(
    name = "simplify_struct_none",
    golden_file = "simplify_struct_none.golden",
    input_files = ["simplify_struct_none.c"],
    transformation = "org.perses.alter.cxx.SimplifyStructTransformation",
)
