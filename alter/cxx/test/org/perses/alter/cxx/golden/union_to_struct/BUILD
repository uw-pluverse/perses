load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "union_to_struct",
    golden_file = "union_to_struct.golden",
    input_files = ["union_to_struct.c"],
    transformation = "org.perses.alter.cxx.UnionToStructTransformation",
)

alter_transformation_golden_test(
    name = "union_to_struct_none",
    golden_file = "union_to_struct_none.golden",
    input_files = ["union_to_struct_none.c"],
    transformation = "org.perses.alter.cxx.UnionToStructTransformation",
)
