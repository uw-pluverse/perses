load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")
load("//alter/test:alter_golden_test.bzl", "alter_transformation_command_line_binary")

package(default_visibility = ["//visibility:public"])

alter_transformation_command_line_binary("cxx")

kt_jvm_test(
    name = "TypedefToTypeTransformationTest",
    srcs = ["TypedefToTypeTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.TypedefToTypeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "AggregateToScalarTransformationTest",
    srcs = ["AggregateToScalarTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.AggregateToScalarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedVarTransformationTest",
    srcs = ["RemoveUnusedVarTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveUnusedVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CallExprToValueTransformationTest",
    srcs = ["CallExprToValueTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CallExprToValueTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceFunctionDefWithDeclTransformationTest",
    srcs = ["ReplaceFunctionDefWithDeclTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceFunctionDefWithDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedFunctionTransformationTest",
    srcs = ["RemoveUnusedFunctionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveUnusedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedEnumMemberTransformationTest",
    srcs = ["RemoveUnusedEnumMemberTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveUnusedEnumMemberTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveEnumMemberValueTransformationTest",
    srcs = ["RemoveEnumMemberValueTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveEnumMemberValueTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReturnVoidTransformationTest",
    srcs = ["ReturnVoidTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReturnVoidTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyCallExprTransformationTest",
    srcs = ["SimplifyCallExprTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimplifyCallExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyCommaExprTransformationTest",
    srcs = ["SimplifyCommaExprTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimplifyCommaExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyIfTransformationTest",
    srcs = ["SimplifyIfTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimplifyIfTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "BinOpSimplificationTransformationTest",
    srcs = ["BinOpSimplificationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.BinOpSimplificationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "UnionToStructTransformationTest",
    srcs = ["UnionToStructTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.UnionToStructTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "LiftAssignmentExprTransformationTest",
    srcs = ["LiftAssignmentExprTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.LiftAssignmentExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveAddrTakenTransformationTest",
    srcs = ["RemoveAddrTakenTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveAddrTakenTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveArrayTransformationTest",
    srcs = ["RemoveArrayTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveArrayTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemovePointerTransformationTest",
    srcs = ["RemovePointerTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemovePointerTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveUnusedStructFieldTransformationTest",
    srcs = ["RemoveUnusedStructFieldTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveUnusedStructFieldTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "EmptyStructToIntTransformationTest",
    srcs = ["EmptyStructToIntTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.EmptyStructToIntTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CombineGlobalVarDeclTransformationTest",
    srcs = ["CombineGlobalVarDeclTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CombineGlobalVarDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MergeDeclarationsAcrossTypesTransformationTest",
    srcs = ["MergeDeclarationsAcrossTypesTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MergeDeclarationsAcrossTypesTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CombineLocalVarDeclTransformationTest",
    srcs = ["CombineLocalVarDeclTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CombineLocalVarDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceUndefinedFunctionTransformationTest",
    srcs = ["ReplaceUndefinedFunctionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceUndefinedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "UnifyFunctionDeclTransformationTest",
    srcs = ["UnifyFunctionDeclTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.UnifyFunctionDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyStructUnionDeclTransformationTest",
    srcs = ["SimplifyStructUnionDeclTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimplifyStructUnionDeclTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RenameVarTransformationTest",
    srcs = ["RenameVarTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RenameVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RenameFunTransformationTest",
    srcs = ["RenameFunTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RenameFunTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RenameParamTransformationTest",
    srcs = ["RenameParamTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RenameParamTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ParamToLocalTransformationTest",
    srcs = ["ParamToLocalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ParamToLocalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ParamToGlobalTransformationTest",
    srcs = ["ParamToGlobalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ParamToGlobalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceArrayAccessWithIndexTransformationTest",
    srcs = ["ReplaceArrayAccessWithIndexTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceArrayAccessWithIndexTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReduceArraySizeTransformationTest",
    srcs = ["ReduceArraySizeTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReduceArraySizeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReduceArrayDimTransformationTest",
    srcs = ["ReduceArrayDimTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReduceArrayDimTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReducePointerPairsTransformationTest",
    srcs = ["ReducePointerPairsTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReducePointerPairsTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceArrayIndexVarTransformationTest",
    srcs = ["ReplaceArrayIndexVarTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceArrayIndexVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "LocalToGlobalTransformationTest",
    srcs = ["LocalToGlobalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.LocalToGlobalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveNestedFunctionTransformationTest",
    srcs = ["RemoveNestedFunctionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveNestedFunctionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CopyPropagationTransformationTest",
    srcs = ["CopyPropagationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CopyPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReducePointerLevelTransformationTest",
    srcs = ["ReducePointerLevelTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReducePointerLevelTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimpleInlinerTransformationTest",
    srcs = ["SimpleInlinerTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimpleInlinerTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceCallExprTransformationTest",
    srcs = ["ReplaceCallExprTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceCallExprTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceSimpleTypedefTransformationTest",
    srcs = ["ReplaceSimpleTypedefTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceSimpleTypedefTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceOneLevelTypedefTypeTransformationTest",
    srcs = ["ReplaceOneLevelTypedefTypeTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceOneLevelTypedefTypeTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MoveFunctionBodyTransformationTest",
    srcs = ["MoveFunctionBodyTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MoveFunctionBodyTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MoveGlobalVarTransformationTest",
    srcs = ["MoveGlobalVarTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MoveGlobalVarTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SimplifyStructTransformationTest",
    srcs = ["SimplifyStructTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SimplifyStructTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RedirectFunctionReferenceTransformationTest",
    srcs = ["RedirectFunctionReferenceTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RedirectFunctionReferenceTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "FoldBuiltinSizeofTransformationTest",
    srcs = ["FoldBuiltinSizeofTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.FoldBuiltinSizeofTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "FoldConstantExpressionTransformationTest",
    srcs = ["FoldConstantExpressionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.FoldConstantExpressionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveEmptyThenBranchTransformationTest",
    srcs = ["RemoveEmptyThenBranchTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveEmptyThenBranchTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MergeNestedIfsTransformationTest",
    srcs = ["MergeNestedIfsTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MergeNestedIfsTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CompoundLiteralPropagationTransformationTest",
    srcs = ["CompoundLiteralPropagationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CompoundLiteralPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "PromoteFunctionToMainTransformationTest",
    srcs = ["PromoteFunctionToMainTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.PromoteFunctionToMainTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CompoundAssignmentToIncrementTransformationTest",
    srcs = ["CompoundAssignmentToIncrementTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CompoundAssignmentToIncrementTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ConditionToNegationTransformationTest",
    srcs = ["ConditionToNegationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ConditionToNegationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ConditionalToLogicalTransformationTest",
    srcs = ["ConditionalToLogicalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ConditionalToLogicalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceEarlyExitTransformationTest",
    srcs = ["ReplaceEarlyExitTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceEarlyExitTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MoveStatementIntoForHeaderTransformationTest",
    srcs = ["MoveStatementIntoForHeaderTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MoveStatementIntoForHeaderTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "EmptyBlockToSemicolonTransformationTest",
    srcs = ["EmptyBlockToSemicolonTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.EmptyBlockToSemicolonTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "RemoveNegationFromConditionalTransformationTest",
    srcs = ["RemoveNegationFromConditionalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.RemoveNegationFromConditionalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "AssignmentToReturnTransformationTest",
    srcs = ["AssignmentToReturnTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.AssignmentToReturnTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReturnValueToZeroTransformationTest",
    srcs = ["ReturnValueToZeroTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReturnValueToZeroTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "InlineTagDefinitionTransformationTest",
    srcs = ["InlineTagDefinitionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.InlineTagDefinitionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "FoldAssignmentIntoDeclarationTransformationTest",
    srcs = ["FoldAssignmentIntoDeclarationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.FoldAssignmentIntoDeclarationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "GlobalToLocalTransformationTest",
    srcs = ["GlobalToLocalTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.GlobalToLocalTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceIdentifierTransformationTest",
    srcs = ["ReplaceIdentifierTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceIdentifierTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ReplaceGotoTransformationTest",
    srcs = ["ReplaceGotoTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ReplaceGotoTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "LoopToLastIterationTransformationTest",
    srcs = ["LoopToLastIterationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.LoopToLastIterationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "CountDownLoopTransformationTest",
    srcs = ["CountDownLoopTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.CountDownLoopTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ForToWhileTransformationTest",
    srcs = ["ForToWhileTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ForToWhileTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MoveStepToLoopConditionTransformationTest",
    srcs = ["MoveStepToLoopConditionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MoveStepToLoopConditionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "MoveBreakToLoopConditionTransformationTest",
    srcs = ["MoveBreakToLoopConditionTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.MoveBreakToLoopConditionTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "SubscriptToDereferenceTransformationTest",
    srcs = ["SubscriptToDereferenceTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.SubscriptToDereferenceTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "UnwrapLoopTransformationTest",
    srcs = ["UnwrapLoopTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.UnwrapLoopTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "AssignmentToCompoundAssignmentTransformationTest",
    srcs = ["AssignmentToCompoundAssignmentTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.AssignmentToCompoundAssignmentTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)

kt_jvm_test(
    name = "ExpressionPropagationTransformationTest",
    srcs = ["ExpressionPropagationTransformationTest.kt"],
    test_class = "org.perses.alter.cxx.ExpressionPropagationTransformationTest",
    deps = [
        "//:guava",
        "//:truth",
        "//alter/cxx/src/org/perses/alter/cxx",
    ],
)
