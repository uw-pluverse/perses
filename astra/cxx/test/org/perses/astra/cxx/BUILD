load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")
load("//astra/test:astra_golden_test.bzl", "astra_transformation_command_line_binary")

package(default_visibility = ["//visibility:public"])

astra_transformation_command_line_binary("cxx")

kt_jvm_test(
    name = "TypedefToTypeTransformationTest",
    srcs = ["TypedefToTypeTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.TypedefToTypeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "AggregateToScalarTransformationTest",
    srcs = ["AggregateToScalarTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.AggregateToScalarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedVarTransformationTest",
    srcs = ["RemoveUnusedVarTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveUnusedVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CallExprToValueTransformationTest",
    srcs = ["CallExprToValueTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CallExprToValueTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceFunctionDefWithDeclTransformationTest",
    srcs = ["ReplaceFunctionDefWithDeclTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceFunctionDefWithDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedFunctionTransformationTest",
    srcs = ["RemoveUnusedFunctionTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveUnusedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedEnumMemberTransformationTest",
    srcs = ["RemoveUnusedEnumMemberTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveUnusedEnumMemberTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveEnumMemberValueTransformationTest",
    srcs = ["RemoveEnumMemberValueTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveEnumMemberValueTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReturnVoidTransformationTest",
    srcs = ["ReturnVoidTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReturnVoidTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyCallExprTransformationTest",
    srcs = ["SimplifyCallExprTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimplifyCallExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyCommaExprTransformationTest",
    srcs = ["SimplifyCommaExprTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimplifyCommaExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyIfTransformationTest",
    srcs = ["SimplifyIfTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimplifyIfTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "BinOpSimplificationTransformationTest",
    srcs = ["BinOpSimplificationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.BinOpSimplificationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "UnionToStructTransformationTest",
    srcs = ["UnionToStructTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.UnionToStructTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "LiftAssignmentExprTransformationTest",
    srcs = ["LiftAssignmentExprTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.LiftAssignmentExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveAddrTakenTransformationTest",
    srcs = ["RemoveAddrTakenTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveAddrTakenTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveArrayTransformationTest",
    srcs = ["RemoveArrayTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveArrayTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemovePointerTransformationTest",
    srcs = ["RemovePointerTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemovePointerTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedStructFieldTransformationTest",
    srcs = ["RemoveUnusedStructFieldTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveUnusedStructFieldTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "EmptyStructToIntTransformationTest",
    srcs = ["EmptyStructToIntTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.EmptyStructToIntTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CombineGlobalVarDeclTransformationTest",
    srcs = ["CombineGlobalVarDeclTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CombineGlobalVarDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "MergeDeclarationsAcrossTypesTransformationTest",
    srcs = ["MergeDeclarationsAcrossTypesTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.MergeDeclarationsAcrossTypesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CombineLocalVarDeclTransformationTest",
    srcs = ["CombineLocalVarDeclTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CombineLocalVarDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceUndefinedFunctionTransformationTest",
    srcs = ["ReplaceUndefinedFunctionTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceUndefinedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "UnifyFunctionDeclTransformationTest",
    srcs = ["UnifyFunctionDeclTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.UnifyFunctionDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyStructUnionDeclTransformationTest",
    srcs = ["SimplifyStructUnionDeclTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimplifyStructUnionDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RenameVarTransformationTest",
    srcs = ["RenameVarTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RenameVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RenameFunTransformationTest",
    srcs = ["RenameFunTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RenameFunTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RenameParamTransformationTest",
    srcs = ["RenameParamTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RenameParamTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ParamToLocalTransformationTest",
    srcs = ["ParamToLocalTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ParamToLocalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ParamToGlobalTransformationTest",
    srcs = ["ParamToGlobalTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ParamToGlobalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceArrayAccessWithIndexTransformationTest",
    srcs = ["ReplaceArrayAccessWithIndexTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceArrayAccessWithIndexTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReduceArraySizeTransformationTest",
    srcs = ["ReduceArraySizeTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReduceArraySizeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReduceArrayDimTransformationTest",
    srcs = ["ReduceArrayDimTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReduceArrayDimTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReducePointerPairsTransformationTest",
    srcs = ["ReducePointerPairsTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReducePointerPairsTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceArrayIndexVarTransformationTest",
    srcs = ["ReplaceArrayIndexVarTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceArrayIndexVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "LocalToGlobalTransformationTest",
    srcs = ["LocalToGlobalTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.LocalToGlobalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveNestedFunctionTransformationTest",
    srcs = ["RemoveNestedFunctionTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveNestedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CopyPropagationTransformationTest",
    srcs = ["CopyPropagationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CopyPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReducePointerLevelTransformationTest",
    srcs = ["ReducePointerLevelTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReducePointerLevelTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimpleInlinerTransformationTest",
    srcs = ["SimpleInlinerTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimpleInlinerTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceCallExprTransformationTest",
    srcs = ["ReplaceCallExprTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceCallExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceSimpleTypedefTransformationTest",
    srcs = ["ReplaceSimpleTypedefTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceSimpleTypedefTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceOneLevelTypedefTypeTransformationTest",
    srcs = ["ReplaceOneLevelTypedefTypeTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceOneLevelTypedefTypeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "MoveFunctionBodyTransformationTest",
    srcs = ["MoveFunctionBodyTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.MoveFunctionBodyTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "MoveGlobalVarTransformationTest",
    srcs = ["MoveGlobalVarTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.MoveGlobalVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyStructTransformationTest",
    srcs = ["SimplifyStructTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.SimplifyStructTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RedirectFunctionReferenceTransformationTest",
    srcs = ["RedirectFunctionReferenceTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RedirectFunctionReferenceTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "FoldBuiltinSizeofTransformationTest",
    srcs = ["FoldBuiltinSizeofTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.FoldBuiltinSizeofTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "FoldConstantExpressionTransformationTest",
    srcs = ["FoldConstantExpressionTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.FoldConstantExpressionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveEmptyThenBranchTransformationTest",
    srcs = ["RemoveEmptyThenBranchTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.RemoveEmptyThenBranchTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "MergeNestedIfsTransformationTest",
    srcs = ["MergeNestedIfsTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.MergeNestedIfsTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CompoundLiteralPropagationTransformationTest",
    srcs = ["CompoundLiteralPropagationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CompoundLiteralPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "PromoteFunctionToMainTransformationTest",
    srcs = ["PromoteFunctionToMainTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.PromoteFunctionToMainTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CompoundAssignmentToIncrementTransformationTest",
    srcs = ["CompoundAssignmentToIncrementTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CompoundAssignmentToIncrementTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ConditionToNegationTransformationTest",
    srcs = ["ConditionToNegationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ConditionToNegationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ConditionalToLogicalTransformationTest",
    srcs = ["ConditionalToLogicalTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ConditionalToLogicalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "AssignmentToReturnTransformationTest",
    srcs = ["AssignmentToReturnTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.AssignmentToReturnTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReturnValueToZeroTransformationTest",
    srcs = ["ReturnValueToZeroTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReturnValueToZeroTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "InlineTagDefinitionTransformationTest",
    srcs = ["InlineTagDefinitionTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.InlineTagDefinitionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "FoldAssignmentIntoDeclarationTransformationTest",
    srcs = ["FoldAssignmentIntoDeclarationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.FoldAssignmentIntoDeclarationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "GlobalToLocalTransformationTest",
    srcs = ["GlobalToLocalTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.GlobalToLocalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceIdentifierTransformationTest",
    srcs = ["ReplaceIdentifierTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceIdentifierTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceGotoTransformationTest",
    srcs = ["ReplaceGotoTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ReplaceGotoTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "LoopToLastIterationTransformationTest",
    srcs = ["LoopToLastIterationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.LoopToLastIterationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "CountDownLoopTransformationTest",
    srcs = ["CountDownLoopTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.CountDownLoopTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ForToWhileTransformationTest",
    srcs = ["ForToWhileTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ForToWhileTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "UnwrapLoopTransformationTest",
    srcs = ["UnwrapLoopTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.UnwrapLoopTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "AssignmentToCompoundAssignmentTransformationTest",
    srcs = ["AssignmentToCompoundAssignmentTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.AssignmentToCompoundAssignmentTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)

kt_jvm_test(
    name = "ExpressionPropagationTransformationTest",
    srcs = ["ExpressionPropagationTransformationTest.kt"],
    test_class = "org.perses.astra.cxx.ExpressionPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//astra/cxx/src/org/perses/astra/cxx",
    ],
)
