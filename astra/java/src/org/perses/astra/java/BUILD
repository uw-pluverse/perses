load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_library")

package(default_visibility = ["//visibility:public"])

kt_jvm_library(
    name = "java",
    srcs = [
        "AbstractCrossFileJdtTransformation.kt",
        "AbstractJdtTransformation.kt",
        "DropReceiverQualifierTransformation.kt",
        "DropTrailingCallTransformation.kt",
        "InlineLocalVariableTransformation.kt",
        "JdtEdits.kt",
        "MakeAbstractMethodConcreteTransformation.kt",
        "MakeMethodVoidTransformation.kt",
        "MethodToFieldTransformation.kt",
        "MoveNestedTypeToTopLevelTransformation.kt",
        "MoveTypeAcrossPackagesTransformation.kt",
        "MoveTypeToReferencingFileTransformation.kt",
        "OverrideFamilies.kt",
        "RemoveBaseClassAcrossFilesTransformation.kt",
        "RemoveImplementedInterfaceTransformation.kt",
        "RemoveMethodParameterAcrossFilesTransformation.kt",
        "RemoveMethodParameterTransformation.kt",
        "RemoveModifierTransformation.kt",
        "RemoveOverrideAcrossFilesTransformation.kt",
        "RemoveTypeParameterAcrossFilesTransformation.kt",
        "RemoveTypeParameterTransformation.kt",
        "ReplaceDeclarationWithInitializerTransformation.kt",
        "ReplaceExpressionWithDefaultTransformation.kt",
        "ReplaceTypeWithSupertypeTransformation.kt",
    ],
    deps = [
        "//:guava",
        "//astra/core/src/org/perses/astra:core",
        "//astra/java:jdt",
        "//src/org/perses/program",
        "//src/org/perses/reduction/crossfile:crossfile_transformation",
        "//src/org/perses/util",
    ],
)
