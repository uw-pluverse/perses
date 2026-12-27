load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "fold_assignment_into_declaration",
    golden_file = "fold_assignment_into_declaration.golden",
    input_files = ["fold_assignment_into_declaration.c"],
    transformation = "org.perses.astra.cxx.FoldAssignmentIntoDeclarationTransformation",
)

astra_transformation_golden_test(
    name = "fold_assignment_into_declaration_none",
    golden_file = "fold_assignment_into_declaration_none.golden",
    input_files = ["fold_assignment_into_declaration_none.c"],
    transformation = "org.perses.astra.cxx.FoldAssignmentIntoDeclarationTransformation",
)
