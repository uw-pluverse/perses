load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simplify_struct_union_decl",
    golden_file = "simplify_struct_union_decl.golden",
    input_files = ["simplify_struct_union_decl.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructUnionDeclTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct_union_decl_none",
    golden_file = "simplify_struct_union_decl_none.golden",
    input_files = ["simplify_struct_union_decl_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructUnionDeclTransformation",
)
