load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_declaration_with_initializer",
    golden_file = "replace_declaration_with_initializer.golden",
    input_files = ["replace_declaration_with_initializer.java.txt"],
    transformation = "org.perses.astra.java.ReplaceDeclarationWithInitializerTransformation",
)

astra_transformation_golden_test(
    name = "replace_declaration_with_initializer_none",
    golden_file = "replace_declaration_with_initializer_none.golden",
    input_files = ["replace_declaration_with_initializer_none.java.txt"],
    transformation = "org.perses.astra.java.ReplaceDeclarationWithInitializerTransformation",
)
