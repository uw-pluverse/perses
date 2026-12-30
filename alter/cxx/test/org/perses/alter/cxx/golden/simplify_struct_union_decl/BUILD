load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simplify_struct_union_decl",
    golden_file = "simplify_struct_union_decl.golden",
    input_files = ["simplify_struct_union_decl.c"],
    transformation = "org.perses.alter.cxx.SimplifyStructUnionDeclTransformation",
)

alter_transformation_golden_test(
    name = "simplify_struct_union_decl_none",
    golden_file = "simplify_struct_union_decl_none.golden",
    input_files = ["simplify_struct_union_decl_none.c"],
    transformation = "org.perses.alter.cxx.SimplifyStructUnionDeclTransformation",
)
