load(
    "//alter/java/test/org/perses/alter/java:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_declaration_with_initializer",
    golden_file = "replace_declaration_with_initializer.golden",
    input_files = ["replace_declaration_with_initializer.java.txt"],
    transformation = "org.perses.alter.java.ReplaceDeclarationWithInitializerTransformation",
)

alter_transformation_golden_test(
    name = "replace_declaration_with_initializer_none",
    golden_file = "replace_declaration_with_initializer_none.golden",
    input_files = ["replace_declaration_with_initializer_none.java.txt"],
    transformation = "org.perses.alter.java.ReplaceDeclarationWithInitializerTransformation",
)
