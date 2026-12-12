load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")
load("//astra/test:astra_golden_test.bzl", "astra_transformation_command_line_binary")

package(default_visibility = ["//visibility:public"])

# The shared producer, with this language's transformations on the runtime path. It drives both the
# per-file and cross-file golden tests (it dispatches on the transformation interface).
astra_transformation_command_line_binary("java")

kt_jvm_test(
    name = "RemoveModifierTransformationTest",
    srcs = ["RemoveModifierTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveModifierTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "RemoveMethodParameterTransformationTest",
    srcs = ["RemoveMethodParameterTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveMethodParameterTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "RemoveTypeParameterTransformationTest",
    srcs = ["RemoveTypeParameterTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveTypeParameterTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "MakeAbstractMethodConcreteTransformationTest",
    srcs = ["MakeAbstractMethodConcreteTransformationTest.kt"],
    test_class = "org.perses.astra.java.MakeAbstractMethodConcreteTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "RemoveImplementedInterfaceTransformationTest",
    srcs = ["RemoveImplementedInterfaceTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveImplementedInterfaceTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "MoveNestedTypeToTopLevelTransformationTest",
    srcs = ["MoveNestedTypeToTopLevelTransformationTest.kt"],
    test_class = "org.perses.astra.java.MoveNestedTypeToTopLevelTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "ReplaceTypeWithSupertypeTransformationTest",
    srcs = ["ReplaceTypeWithSupertypeTransformationTest.kt"],
    test_class = "org.perses.astra.java.ReplaceTypeWithSupertypeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "MakeMethodVoidTransformationTest",
    srcs = ["MakeMethodVoidTransformationTest.kt"],
    test_class = "org.perses.astra.java.MakeMethodVoidTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "DropReceiverQualifierTransformationTest",
    srcs = ["DropReceiverQualifierTransformationTest.kt"],
    test_class = "org.perses.astra.java.DropReceiverQualifierTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "DropTrailingCallTransformationTest",
    srcs = ["DropTrailingCallTransformationTest.kt"],
    test_class = "org.perses.astra.java.DropTrailingCallTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "ReplaceExpressionWithDefaultTransformationTest",
    srcs = ["ReplaceExpressionWithDefaultTransformationTest.kt"],
    test_class = "org.perses.astra.java.ReplaceExpressionWithDefaultTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "ReplaceDeclarationWithInitializerTransformationTest",
    srcs = ["ReplaceDeclarationWithInitializerTransformationTest.kt"],
    test_class = "org.perses.astra.java.ReplaceDeclarationWithInitializerTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "InlineLocalVariableTransformationTest",
    srcs = ["InlineLocalVariableTransformationTest.kt"],
    test_class = "org.perses.astra.java.InlineLocalVariableTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "MethodToFieldTransformationTest",
    srcs = ["MethodToFieldTransformationTest.kt"],
    test_class = "org.perses.astra.java.MethodToFieldTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
    ],
)

kt_jvm_test(
    name = "AbstractCrossFileJdtTransformationTest",
    srcs = ["AbstractCrossFileJdtTransformationTest.kt"],
    test_class = "org.perses.astra.java.AbstractCrossFileJdtTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java:jdt",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "RemoveOverrideAcrossFilesTransformationTest",
    srcs = ["RemoveOverrideAcrossFilesTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveOverrideAcrossFilesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "RemoveMethodParameterAcrossFilesTransformationTest",
    srcs = ["RemoveMethodParameterAcrossFilesTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveMethodParameterAcrossFilesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "RemoveTypeParameterAcrossFilesTransformationTest",
    srcs = ["RemoveTypeParameterAcrossFilesTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "RemoveBaseClassAcrossFilesTransformationTest",
    srcs = ["RemoveBaseClassAcrossFilesTransformationTest.kt"],
    test_class = "org.perses.astra.java.RemoveBaseClassAcrossFilesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "MoveTypeToReferencingFileTransformationTest",
    srcs = ["MoveTypeToReferencingFileTransformationTest.kt"],
    test_class = "org.perses.astra.java.MoveTypeToReferencingFileTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)

kt_jvm_test(
    name = "MoveTypeAcrossPackagesTransformationTest",
    srcs = ["MoveTypeAcrossPackagesTransformationTest.kt"],
    test_class = "org.perses.astra.java.MoveTypeAcrossPackagesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/java/src/org/perses/astra/java",
        "//src/org/perses/grammar/java:language_kind",
        "//src/org/perses/program",
        "//src/org/perses/util",
    ],
)
