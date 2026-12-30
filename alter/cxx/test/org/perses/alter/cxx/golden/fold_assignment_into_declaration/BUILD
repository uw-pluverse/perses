load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "fold_assignment_into_declaration",
    golden_file = "fold_assignment_into_declaration.golden",
    input_files = ["fold_assignment_into_declaration.c"],
    transformation = "org.perses.alter.cxx.FoldAssignmentIntoDeclarationTransformation",
)

alter_transformation_golden_test(
    name = "fold_assignment_into_declaration_none",
    golden_file = "fold_assignment_into_declaration_none.golden",
    input_files = ["fold_assignment_into_declaration_none.c"],
    transformation = "org.perses.alter.cxx.FoldAssignmentIntoDeclarationTransformation",
)
