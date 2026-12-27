load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "aggregate_to_scalar_global_array",
    golden_file = "aggregate_to_scalar_global_array.golden",
    input_files = ["aggregate_to_scalar_global_array.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_struct_members",
    golden_file = "aggregate_to_scalar_struct_members.golden",
    input_files = ["aggregate_to_scalar_struct_members.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_two_aggregates",
    golden_file = "aggregate_to_scalar_two_aggregates.golden",
    input_files = ["aggregate_to_scalar_two_aggregates.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_mixed",
    golden_file = "aggregate_to_scalar_mixed.golden",
    input_files = ["aggregate_to_scalar_mixed.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "aggregate_to_scalar_parameter",
    golden_file = "aggregate_to_scalar_parameter.golden",
    input_files = ["aggregate_to_scalar_parameter.c"],
    transformation = "org.perses.astra.cxx.AggregateToScalarTransformation",
)

astra_transformation_golden_test(
    name = "replace_function_def_with_decl",
    golden_file = "replace_function_def_with_decl.golden",
    input_files = ["replace_function_def_with_decl.c"],
    transformation = "org.perses.astra.cxx.ReplaceFunctionDefWithDeclTransformation",
)

astra_transformation_golden_test(
    name = "typedef_to_type",
    golden_file = "typedef_to_type.golden",
    input_files = ["typedef_to_type.c"],
    transformation = "org.perses.astra.cxx.TypedefToTypeTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_function",
    golden_file = "remove_unused_function.golden",
    input_files = ["remove_unused_function.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_var",
    golden_file = "remove_unused_var.golden",
    input_files = ["remove_unused_var.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_var_struct",
    golden_file = "remove_unused_var_struct.golden",
    input_files = ["remove_unused_var_struct.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_var_all_used",
    golden_file = "remove_unused_var_all_used.golden",
    input_files = ["remove_unused_var_all_used.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_enum_member",
    golden_file = "remove_unused_enum_member.golden",
    input_files = ["remove_unused_enum_member.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedEnumMemberTransformation",
)

astra_transformation_golden_test(
    name = "callexpr_to_value",
    golden_file = "callexpr_to_value.golden",
    input_files = ["callexpr_to_value.c"],
    transformation = "org.perses.astra.cxx.CallExprToValueTransformation",
)

astra_transformation_golden_test(
    name = "callexpr_to_value_aggregate",
    golden_file = "callexpr_to_value_aggregate.golden",
    input_files = ["callexpr_to_value_aggregate.c"],
    transformation = "org.perses.astra.cxx.CallExprToValueTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_enum_member_all_used",
    golden_file = "remove_unused_enum_member_all_used.golden",
    input_files = ["remove_unused_enum_member_all_used.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedEnumMemberTransformation",
)

astra_transformation_golden_test(
    name = "remove_enum_member_value",
    golden_file = "remove_enum_member_value.golden",
    input_files = ["remove_enum_member_value.c"],
    transformation = "org.perses.astra.cxx.RemoveEnumMemberValueTransformation",
)

astra_transformation_golden_test(
    name = "remove_enum_member_value_no_value",
    golden_file = "remove_enum_member_value_no_value.golden",
    input_files = ["remove_enum_member_value_no_value.c"],
    transformation = "org.perses.astra.cxx.RemoveEnumMemberValueTransformation",
)

astra_transformation_golden_test(
    name = "return_void",
    golden_file = "return_void.golden",
    input_files = ["return_void.c"],
    transformation = "org.perses.astra.cxx.ReturnVoidTransformation",
)

astra_transformation_golden_test(
    name = "return_void_all_void",
    golden_file = "return_void_all_void.golden",
    input_files = ["return_void_all_void.c"],
    transformation = "org.perses.astra.cxx.ReturnVoidTransformation",
)

astra_transformation_golden_test(
    name = "simplify_call_expr",
    golden_file = "simplify_call_expr.golden",
    input_files = ["simplify_call_expr.c"],
    transformation = "org.perses.astra.cxx.SimplifyCallExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_call_expr_no_calls",
    golden_file = "simplify_call_expr_no_calls.golden",
    input_files = ["simplify_call_expr_no_calls.c"],
    transformation = "org.perses.astra.cxx.SimplifyCallExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_comma_expr",
    golden_file = "simplify_comma_expr.golden",
    input_files = ["simplify_comma_expr.c"],
    transformation = "org.perses.astra.cxx.SimplifyCommaExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_comma_expr_none",
    golden_file = "simplify_comma_expr_none.golden",
    input_files = ["simplify_comma_expr_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyCommaExprTransformation",
)

astra_transformation_golden_test(
    name = "simplify_if",
    golden_file = "simplify_if.golden",
    input_files = ["simplify_if.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)

astra_transformation_golden_test(
    name = "simplify_if_braceless",
    golden_file = "simplify_if_braceless.golden",
    input_files = ["simplify_if_braceless.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)

astra_transformation_golden_test(
    name = "simplify_if_none",
    golden_file = "simplify_if_none.golden",
    input_files = ["simplify_if_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)

astra_transformation_golden_test(
    name = "binop_simplification",
    golden_file = "binop_simplification.golden",
    input_files = ["binop_simplification.c"],
    transformation = "org.perses.astra.cxx.BinOpSimplificationTransformation",
)

astra_transformation_golden_test(
    name = "binop_simplification_none",
    golden_file = "binop_simplification_none.golden",
    input_files = ["binop_simplification_none.c"],
    transformation = "org.perses.astra.cxx.BinOpSimplificationTransformation",
)

astra_transformation_golden_test(
    name = "union_to_struct",
    golden_file = "union_to_struct.golden",
    input_files = ["union_to_struct.c"],
    transformation = "org.perses.astra.cxx.UnionToStructTransformation",
)

astra_transformation_golden_test(
    name = "union_to_struct_none",
    golden_file = "union_to_struct_none.golden",
    input_files = ["union_to_struct_none.c"],
    transformation = "org.perses.astra.cxx.UnionToStructTransformation",
)

astra_transformation_golden_test(
    name = "lift_assignment_expr",
    golden_file = "lift_assignment_expr.golden",
    input_files = ["lift_assignment_expr.c"],
    transformation = "org.perses.astra.cxx.LiftAssignmentExprTransformation",
)

astra_transformation_golden_test(
    name = "lift_assignment_expr_none",
    golden_file = "lift_assignment_expr_none.golden",
    input_files = ["lift_assignment_expr_none.c"],
    transformation = "org.perses.astra.cxx.LiftAssignmentExprTransformation",
)

astra_transformation_golden_test(
    name = "remove_array",
    golden_file = "remove_array.golden",
    input_files = ["remove_array.c"],
    transformation = "org.perses.astra.cxx.RemoveArrayTransformation",
)

astra_transformation_golden_test(
    name = "remove_array_none",
    golden_file = "remove_array_none.golden",
    input_files = ["remove_array_none.c"],
    transformation = "org.perses.astra.cxx.RemoveArrayTransformation",
)

astra_transformation_golden_test(
    name = "remove_pointer",
    golden_file = "remove_pointer.golden",
    input_files = ["remove_pointer.c"],
    transformation = "org.perses.astra.cxx.RemovePointerTransformation",
)

astra_transformation_golden_test(
    name = "remove_pointer_none",
    golden_file = "remove_pointer_none.golden",
    input_files = ["remove_pointer_none.c"],
    transformation = "org.perses.astra.cxx.RemovePointerTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_struct_field",
    golden_file = "remove_unused_struct_field.golden",
    input_files = ["remove_unused_struct_field.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedStructFieldTransformation",
)

astra_transformation_golden_test(
    name = "remove_unused_struct_field_none",
    golden_file = "remove_unused_struct_field_none.golden",
    input_files = ["remove_unused_struct_field_none.c"],
    transformation = "org.perses.astra.cxx.RemoveUnusedStructFieldTransformation",
)

astra_transformation_golden_test(
    name = "empty_struct_to_int",
    golden_file = "empty_struct_to_int.golden",
    input_files = ["empty_struct_to_int.c"],
    transformation = "org.perses.astra.cxx.EmptyStructToIntTransformation",
)

astra_transformation_golden_test(
    name = "empty_struct_to_int_none",
    golden_file = "empty_struct_to_int_none.golden",
    input_files = ["empty_struct_to_int_none.c"],
    transformation = "org.perses.astra.cxx.EmptyStructToIntTransformation",
)

astra_transformation_golden_test(
    name = "combine_global_var",
    golden_file = "combine_global_var.golden",
    input_files = ["combine_global_var.c"],
    transformation = "org.perses.astra.cxx.CombineGlobalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "combine_global_var_none",
    golden_file = "combine_global_var_none.golden",
    input_files = ["combine_global_var_none.c"],
    transformation = "org.perses.astra.cxx.CombineGlobalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "combine_local_var",
    golden_file = "combine_local_var.golden",
    input_files = ["combine_local_var.c"],
    transformation = "org.perses.astra.cxx.CombineLocalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "combine_local_var_none",
    golden_file = "combine_local_var_none.golden",
    input_files = ["combine_local_var_none.c"],
    transformation = "org.perses.astra.cxx.CombineLocalVarDeclTransformation",
)

astra_transformation_golden_test(
    name = "merge_declarations_across_types",
    golden_file = "merge_declarations_across_types.golden",
    input_files = ["merge_declarations_across_types.c"],
    transformation = "org.perses.astra.cxx.MergeDeclarationsAcrossTypesTransformation",
)

astra_transformation_golden_test(
    name = "merge_declarations_across_types_none",
    golden_file = "merge_declarations_across_types_none.golden",
    input_files = ["merge_declarations_across_types_none.c"],
    transformation = "org.perses.astra.cxx.MergeDeclarationsAcrossTypesTransformation",
)

astra_transformation_golden_test(
    name = "replace_undefined_function",
    golden_file = "replace_undefined_function.golden",
    input_files = ["replace_undefined_function.c"],
    transformation = "org.perses.astra.cxx.ReplaceUndefinedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "replace_undefined_function_none",
    golden_file = "replace_undefined_function_none.golden",
    input_files = ["replace_undefined_function_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceUndefinedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "remove_addr_taken",
    golden_file = "remove_addr_taken.golden",
    input_files = ["remove_addr_taken.c"],
    transformation = "org.perses.astra.cxx.RemoveAddrTakenTransformation",
)

astra_transformation_golden_test(
    name = "remove_addr_taken_none",
    golden_file = "remove_addr_taken_none.golden",
    input_files = ["remove_addr_taken_none.c"],
    transformation = "org.perses.astra.cxx.RemoveAddrTakenTransformation",
)

astra_transformation_golden_test(
    name = "unify_function_decl",
    golden_file = "unify_function_decl.golden",
    input_files = ["unify_function_decl.c"],
    transformation = "org.perses.astra.cxx.UnifyFunctionDeclTransformation",
)

astra_transformation_golden_test(
    name = "unify_function_decl_none",
    golden_file = "unify_function_decl_none.golden",
    input_files = ["unify_function_decl_none.c"],
    transformation = "org.perses.astra.cxx.UnifyFunctionDeclTransformation",
)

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

astra_transformation_golden_test(
    name = "rename_var",
    golden_file = "rename_var.golden",
    input_files = ["rename_var.c"],
    transformation = "org.perses.astra.cxx.RenameVarTransformation",
)

astra_transformation_golden_test(
    name = "rename_var_none",
    golden_file = "rename_var_none.golden",
    input_files = ["rename_var_none.c"],
    transformation = "org.perses.astra.cxx.RenameVarTransformation",
)

astra_transformation_golden_test(
    name = "rename_fun",
    golden_file = "rename_fun.golden",
    input_files = ["rename_fun.c"],
    transformation = "org.perses.astra.cxx.RenameFunTransformation",
)

astra_transformation_golden_test(
    name = "rename_fun_none",
    golden_file = "rename_fun_none.golden",
    input_files = ["rename_fun_none.c"],
    transformation = "org.perses.astra.cxx.RenameFunTransformation",
)

astra_transformation_golden_test(
    name = "rename_param",
    golden_file = "rename_param.golden",
    input_files = ["rename_param.c"],
    transformation = "org.perses.astra.cxx.RenameParamTransformation",
)

astra_transformation_golden_test(
    name = "rename_param_none",
    golden_file = "rename_param_none.golden",
    input_files = ["rename_param_none.c"],
    transformation = "org.perses.astra.cxx.RenameParamTransformation",
)

astra_transformation_golden_test(
    name = "param_to_local",
    golden_file = "param_to_local.golden",
    input_files = ["param_to_local.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_local_none",
    golden_file = "param_to_local_none.golden",
    input_files = ["param_to_local_none.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_global",
    golden_file = "param_to_global.golden",
    input_files = ["param_to_global.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_global_none",
    golden_file = "param_to_global_none.golden",
    input_files = ["param_to_global_none.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "replace_array_access_with_index",
    golden_file = "replace_array_access_with_index.golden",
    input_files = ["replace_array_access_with_index.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayAccessWithIndexTransformation",
)

astra_transformation_golden_test(
    name = "replace_array_access_with_index_none",
    golden_file = "replace_array_access_with_index_none.golden",
    input_files = ["replace_array_access_with_index_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayAccessWithIndexTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_size",
    golden_file = "reduce_array_size.golden",
    input_files = ["reduce_array_size.c"],
    transformation = "org.perses.astra.cxx.ReduceArraySizeTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_size_none",
    golden_file = "reduce_array_size_none.golden",
    input_files = ["reduce_array_size_none.c"],
    transformation = "org.perses.astra.cxx.ReduceArraySizeTransformation",
)

astra_transformation_golden_test(
    name = "local_to_global",
    golden_file = "local_to_global.golden",
    input_files = ["local_to_global.c"],
    transformation = "org.perses.astra.cxx.LocalToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "local_to_global_none",
    golden_file = "local_to_global_none.golden",
    input_files = ["local_to_global_none.c"],
    transformation = "org.perses.astra.cxx.LocalToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "move_global_var",
    golden_file = "move_global_var.golden",
    input_files = ["move_global_var.c"],
    transformation = "org.perses.astra.cxx.MoveGlobalVarTransformation",
)

astra_transformation_golden_test(
    name = "move_global_var_none",
    golden_file = "move_global_var_none.golden",
    input_files = ["move_global_var_none.c"],
    transformation = "org.perses.astra.cxx.MoveGlobalVarTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_pairs",
    golden_file = "reduce_pointer_pairs.golden",
    input_files = ["reduce_pointer_pairs.c"],
    transformation = "org.perses.astra.cxx.ReducePointerPairsTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_pairs_none",
    golden_file = "reduce_pointer_pairs_none.golden",
    input_files = ["reduce_pointer_pairs_none.c"],
    transformation = "org.perses.astra.cxx.ReducePointerPairsTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_dim",
    golden_file = "reduce_array_dim.golden",
    input_files = ["reduce_array_dim.c"],
    transformation = "org.perses.astra.cxx.ReduceArrayDimTransformation",
)

astra_transformation_golden_test(
    name = "reduce_array_dim_none",
    golden_file = "reduce_array_dim_none.golden",
    input_files = ["reduce_array_dim_none.c"],
    transformation = "org.perses.astra.cxx.ReduceArrayDimTransformation",
)

astra_transformation_golden_test(
    name = "replace_array_index_var",
    golden_file = "replace_array_index_var.golden",
    input_files = ["replace_array_index_var.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayIndexVarTransformation",
)

astra_transformation_golden_test(
    name = "replace_array_index_var_none",
    golden_file = "replace_array_index_var_none.golden",
    input_files = ["replace_array_index_var_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceArrayIndexVarTransformation",
)

astra_transformation_golden_test(
    name = "remove_nested_function",
    golden_file = "remove_nested_function.golden",
    input_files = ["remove_nested_function.c"],
    transformation = "org.perses.astra.cxx.RemoveNestedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "remove_nested_function_none",
    golden_file = "remove_nested_function_none.golden",
    input_files = ["remove_nested_function_none.c"],
    transformation = "org.perses.astra.cxx.RemoveNestedFunctionTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_level",
    golden_file = "reduce_pointer_level.golden",
    input_files = ["reduce_pointer_level.c"],
    transformation = "org.perses.astra.cxx.ReducePointerLevelTransformation",
)

astra_transformation_golden_test(
    name = "reduce_pointer_level_none",
    golden_file = "reduce_pointer_level_none.golden",
    input_files = ["reduce_pointer_level_none.c"],
    transformation = "org.perses.astra.cxx.ReducePointerLevelTransformation",
)

astra_transformation_golden_test(
    name = "simple_inliner",
    golden_file = "simple_inliner.golden",
    input_files = ["simple_inliner.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)

astra_transformation_golden_test(
    name = "simple_inliner_knr",
    golden_file = "simple_inliner_knr.golden",
    input_files = ["simple_inliner_knr.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)

astra_transformation_golden_test(
    name = "simple_inliner_none",
    golden_file = "simple_inliner_none.golden",
    input_files = ["simple_inliner_none.c"],
    transformation = "org.perses.astra.cxx.SimpleInlinerTransformation",
)

astra_transformation_golden_test(
    name = "replace_callexpr",
    golden_file = "replace_callexpr.golden",
    input_files = ["replace_callexpr.c"],
    transformation = "org.perses.astra.cxx.ReplaceCallExprTransformation",
)

astra_transformation_golden_test(
    name = "replace_callexpr_none",
    golden_file = "replace_callexpr_none.golden",
    input_files = ["replace_callexpr_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceCallExprTransformation",
)

astra_transformation_golden_test(
    name = "copy_propagation",
    golden_file = "copy_propagation.golden",
    input_files = ["copy_propagation.c"],
    transformation = "org.perses.astra.cxx.CopyPropagationTransformation",
)

astra_transformation_golden_test(
    name = "copy_propagation_none",
    golden_file = "copy_propagation_none.golden",
    input_files = ["copy_propagation_none.c"],
    transformation = "org.perses.astra.cxx.CopyPropagationTransformation",
)

astra_transformation_golden_test(
    name = "replace_simple_typedef",
    golden_file = "replace_simple_typedef.golden",
    input_files = ["replace_simple_typedef.c"],
    transformation = "org.perses.astra.cxx.ReplaceSimpleTypedefTransformation",
)

astra_transformation_golden_test(
    name = "replace_simple_typedef_none",
    golden_file = "replace_simple_typedef_none.golden",
    input_files = ["replace_simple_typedef_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceSimpleTypedefTransformation",
)

astra_transformation_golden_test(
    name = "replace_one_level_typedef_type",
    golden_file = "replace_one_level_typedef_type.golden",
    input_files = ["replace_one_level_typedef_type.c"],
    transformation = "org.perses.astra.cxx.ReplaceOneLevelTypedefTypeTransformation",
)

astra_transformation_golden_test(
    name = "replace_one_level_typedef_type_none",
    golden_file = "replace_one_level_typedef_type_none.golden",
    input_files = ["replace_one_level_typedef_type_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceOneLevelTypedefTypeTransformation",
)

astra_transformation_golden_test(
    name = "move_function_body",
    golden_file = "move_function_body.golden",
    input_files = ["move_function_body.c"],
    transformation = "org.perses.astra.cxx.MoveFunctionBodyTransformation",
)

astra_transformation_golden_test(
    name = "move_function_body_none",
    golden_file = "move_function_body_none.golden",
    input_files = ["move_function_body_none.c"],
    transformation = "org.perses.astra.cxx.MoveFunctionBodyTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct",
    golden_file = "simplify_struct.golden",
    input_files = ["simplify_struct.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct_scalar",
    golden_file = "simplify_struct_scalar.golden",
    input_files = ["simplify_struct_scalar.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct_none",
    golden_file = "simplify_struct_none.golden",
    input_files = ["simplify_struct_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)

astra_transformation_golden_test(
    name = "typedef_to_type_in_attribute",
    golden_file = "typedef_to_type_in_attribute.golden",
    input_files = ["typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.TypedefToTypeTransformation",
)

astra_transformation_golden_test(
    name = "replace_simple_typedef_in_attribute",
    golden_file = "replace_simple_typedef_in_attribute.golden",
    input_files = ["typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.ReplaceSimpleTypedefTransformation",
)

astra_transformation_golden_test(
    name = "replace_one_level_typedef_type_in_attribute",
    golden_file = "replace_one_level_typedef_type_in_attribute.golden",
    input_files = ["typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.ReplaceOneLevelTypedefTypeTransformation",
)

astra_transformation_golden_test(
    name = "redirect_function_reference",
    golden_file = "redirect_function_reference.golden",
    input_files = ["redirect_function_reference.c"],
    transformation = "org.perses.astra.cxx.RedirectFunctionReferenceTransformation",
)

astra_transformation_golden_test(
    name = "redirect_function_reference_none",
    golden_file = "redirect_function_reference_none.golden",
    input_files = ["redirect_function_reference_none.c"],
    transformation = "org.perses.astra.cxx.RedirectFunctionReferenceTransformation",
)

astra_transformation_golden_test(
    name = "fold_builtin_sizeof",
    golden_file = "fold_builtin_sizeof.golden",
    input_files = ["fold_builtin_sizeof.c"],
    transformation = "org.perses.astra.cxx.FoldBuiltinSizeofTransformation",
)

astra_transformation_golden_test(
    name = "fold_builtin_sizeof_none",
    golden_file = "fold_builtin_sizeof_none.golden",
    input_files = ["fold_builtin_sizeof_none.c"],
    transformation = "org.perses.astra.cxx.FoldBuiltinSizeofTransformation",
)

astra_transformation_golden_test(
    name = "compound_literal_propagation",
    golden_file = "compound_literal_propagation.golden",
    input_files = ["compound_literal_propagation.c"],
    transformation = "org.perses.astra.cxx.CompoundLiteralPropagationTransformation",
)

astra_transformation_golden_test(
    name = "compound_literal_propagation_none",
    golden_file = "compound_literal_propagation_none.golden",
    input_files = ["compound_literal_propagation_none.c"],
    transformation = "org.perses.astra.cxx.CompoundLiteralPropagationTransformation",
)

astra_transformation_golden_test(
    name = "promote_function_to_main",
    golden_file = "promote_function_to_main.golden",
    input_files = ["promote_function_to_main.c"],
    transformation = "org.perses.astra.cxx.PromoteFunctionToMainTransformation",
)

astra_transformation_golden_test(
    name = "promote_function_to_main_return_type",
    golden_file = "promote_function_to_main_return_type.golden",
    input_files = ["promote_function_to_main_return_type.c"],
    transformation = "org.perses.astra.cxx.PromoteFunctionToMainTransformation",
)

astra_transformation_golden_test(
    name = "promote_function_to_main_none",
    golden_file = "promote_function_to_main_none.golden",
    input_files = ["promote_function_to_main_none.c"],
    transformation = "org.perses.astra.cxx.PromoteFunctionToMainTransformation",
)

astra_transformation_golden_test(
    name = "compound_assignment_to_increment",
    golden_file = "compound_assignment_to_increment.golden",
    input_files = ["compound_assignment_to_increment.c"],
    transformation = "org.perses.astra.cxx.CompoundAssignmentToIncrementTransformation",
)

astra_transformation_golden_test(
    name = "compound_assignment_to_increment_none",
    golden_file = "compound_assignment_to_increment_none.golden",
    input_files = ["compound_assignment_to_increment_none.c"],
    transformation = "org.perses.astra.cxx.CompoundAssignmentToIncrementTransformation",
)

astra_transformation_golden_test(
    name = "condition_to_negation",
    golden_file = "condition_to_negation.golden",
    input_files = ["condition_to_negation.c"],
    transformation = "org.perses.astra.cxx.ConditionToNegationTransformation",
)

astra_transformation_golden_test(
    name = "condition_to_negation_none",
    golden_file = "condition_to_negation_none.golden",
    input_files = ["condition_to_negation_none.c"],
    transformation = "org.perses.astra.cxx.ConditionToNegationTransformation",
)

astra_transformation_golden_test(
    name = "conditional_to_logical",
    golden_file = "conditional_to_logical.golden",
    input_files = ["conditional_to_logical.c"],
    transformation = "org.perses.astra.cxx.ConditionalToLogicalTransformation",
)

astra_transformation_golden_test(
    name = "conditional_to_logical_none",
    golden_file = "conditional_to_logical_none.golden",
    input_files = ["conditional_to_logical_none.c"],
    transformation = "org.perses.astra.cxx.ConditionalToLogicalTransformation",
)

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

astra_transformation_golden_test(
    name = "count_down_loop",
    golden_file = "count_down_loop.golden",
    input_files = ["count_down_loop.c"],
    transformation = "org.perses.astra.cxx.CountDownLoopTransformation",
)

astra_transformation_golden_test(
    name = "count_down_loop_none",
    golden_file = "count_down_loop_none.golden",
    input_files = ["count_down_loop_none.c"],
    transformation = "org.perses.astra.cxx.CountDownLoopTransformation",
)

astra_transformation_golden_test(
    name = "for_to_while",
    golden_file = "for_to_while.golden",
    input_files = ["for_to_while.c"],
    transformation = "org.perses.astra.cxx.ForToWhileTransformation",
)

astra_transformation_golden_test(
    name = "for_to_while_none",
    golden_file = "for_to_while_none.golden",
    input_files = ["for_to_while_none.c"],
    transformation = "org.perses.astra.cxx.ForToWhileTransformation",
)

astra_transformation_golden_test(
    name = "unwrap_loop",
    golden_file = "unwrap_loop.golden",
    input_files = ["unwrap_loop.c"],
    transformation = "org.perses.astra.cxx.UnwrapLoopTransformation",
)

astra_transformation_golden_test(
    name = "unwrap_loop_none",
    golden_file = "unwrap_loop_none.golden",
    input_files = ["unwrap_loop_none.c"],
    transformation = "org.perses.astra.cxx.UnwrapLoopTransformation",
)

astra_transformation_golden_test(
    name = "param_to_local_knr",
    golden_file = "param_to_local_knr.golden",
    input_files = ["param_knr.c"],
    transformation = "org.perses.astra.cxx.ParamToLocalTransformation",
)

astra_transformation_golden_test(
    name = "param_to_global_knr",
    golden_file = "param_to_global_knr.golden",
    input_files = ["param_knr.c"],
    transformation = "org.perses.astra.cxx.ParamToGlobalTransformation",
)

astra_transformation_golden_test(
    name = "assignment_to_compound_assignment",
    golden_file = "assignment_to_compound_assignment.golden",
    input_files = ["assignment_to_compound_assignment.c"],
    transformation = "org.perses.astra.cxx.AssignmentToCompoundAssignmentTransformation",
)

astra_transformation_golden_test(
    name = "assignment_to_compound_assignment_none",
    golden_file = "assignment_to_compound_assignment_none.golden",
    input_files = ["assignment_to_compound_assignment_none.c"],
    transformation = "org.perses.astra.cxx.AssignmentToCompoundAssignmentTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation",
    golden_file = "expression_propagation.golden",
    input_files = ["expression_propagation.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation_cast",
    golden_file = "expression_propagation_cast.golden",
    input_files = ["expression_propagation_cast.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)

astra_transformation_golden_test(
    name = "expression_propagation_none",
    golden_file = "expression_propagation_none.golden",
    input_files = ["expression_propagation_none.c"],
    transformation = "org.perses.astra.cxx.ExpressionPropagationTransformation",
)
