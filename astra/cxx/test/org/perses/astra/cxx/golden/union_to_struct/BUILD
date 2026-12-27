load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "union_to_struct",
    golden_file = "union_to_struct.golden",
    input_files = ["union_to_struct.c"],
    transformation = "org.perses.astra.cxx.UnionToStructTransformation",
)

astra_transformation_golden_test(
    name = "union_to_struct_none",
    golden_file = "union_to_struct_none.golden",
    input_files = ["union_to_struct_none.c"],
    transformation = "org.perses.astra.cxx.UnionToStructTransformation",
)
