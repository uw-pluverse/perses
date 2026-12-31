/*
 * Copyright (C) 2018-2026 University of Waterloo.
 *
 * This file is part of Perses.
 *
 * Perses is free software; you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 3, or (at your option) any later version.
 *
 * Perses is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * Perses; see the file LICENSE.  If not see <http://www.gnu.org/licenses/>.
 */
package org.perses.reduction.reducer.alter

import com.google.common.collect.ImmutableList
import org.perses.alter.FileBasedProgramTransformation
import org.perses.alter.cxx.AggregateToScalarTransformation
import org.perses.alter.cxx.AssignmentToCompoundAssignmentTransformation
import org.perses.alter.cxx.AssignmentToReturnTransformation
import org.perses.alter.cxx.CallExprToValueTransformation
import org.perses.alter.cxx.CdtDialect
import org.perses.alter.cxx.CombineGlobalVarDeclTransformation
import org.perses.alter.cxx.CombineLocalVarDeclTransformation
import org.perses.alter.cxx.CompoundAssignmentToIncrementTransformation
import org.perses.alter.cxx.CompoundLiteralPropagationTransformation
import org.perses.alter.cxx.ConditionToNegationTransformation
import org.perses.alter.cxx.ConditionalToLogicalTransformation
import org.perses.alter.cxx.CopyPropagationTransformation
import org.perses.alter.cxx.CountDownLoopTransformation
import org.perses.alter.cxx.EmptyBlockToSemicolonTransformation
import org.perses.alter.cxx.EmptyStructToIntTransformation
import org.perses.alter.cxx.ExpressionPropagationTransformation
import org.perses.alter.cxx.FoldAssignmentIntoDeclarationTransformation
import org.perses.alter.cxx.FoldBuiltinSizeofTransformation
import org.perses.alter.cxx.FoldConstantExpressionTransformation
import org.perses.alter.cxx.ForToWhileTransformation
import org.perses.alter.cxx.InlineTagDefinitionTransformation
import org.perses.alter.cxx.LiftAssignmentExprTransformation
import org.perses.alter.cxx.LocalToGlobalTransformation
import org.perses.alter.cxx.LoopToLastIterationTransformation
import org.perses.alter.cxx.MergeDeclarationsAcrossTypesTransformation
import org.perses.alter.cxx.MergeNestedIfsTransformation
import org.perses.alter.cxx.MoveBreakToLoopConditionTransformation
import org.perses.alter.cxx.MoveFunctionBodyTransformation
import org.perses.alter.cxx.MoveGlobalVarTransformation
import org.perses.alter.cxx.MoveStatementIntoForHeaderTransformation
import org.perses.alter.cxx.MoveStepToLoopConditionTransformation
import org.perses.alter.cxx.ParamToGlobalTransformation
import org.perses.alter.cxx.ParamToLocalTransformation
import org.perses.alter.cxx.PromoteFunctionToMainTransformation
import org.perses.alter.cxx.RedirectFunctionReferenceTransformation
import org.perses.alter.cxx.ReduceArrayDimTransformation
import org.perses.alter.cxx.ReduceArraySizeTransformation
import org.perses.alter.cxx.ReducePointerLevelTransformation
import org.perses.alter.cxx.ReducePointerPairsTransformation
import org.perses.alter.cxx.RemoveAddrTakenTransformation
import org.perses.alter.cxx.RemoveArrayTransformation
import org.perses.alter.cxx.RemoveEmptyThenBranchTransformation
import org.perses.alter.cxx.RemoveEnumMemberValueTransformation
import org.perses.alter.cxx.RemoveNegationFromConditionalTransformation
import org.perses.alter.cxx.RemoveNestedFunctionTransformation
import org.perses.alter.cxx.RemovePointerTransformation
import org.perses.alter.cxx.RemoveUnusedEnumMemberTransformation
import org.perses.alter.cxx.RemoveUnusedFunctionTransformation
import org.perses.alter.cxx.RemoveUnusedStructFieldTransformation
import org.perses.alter.cxx.RemoveUnusedVarTransformation
import org.perses.alter.cxx.RenameFunTransformation
import org.perses.alter.cxx.RenameParamTransformation
import org.perses.alter.cxx.RenameVarTransformation
import org.perses.alter.cxx.ReplaceArrayAccessWithIndexTransformation
import org.perses.alter.cxx.ReplaceArrayIndexVarTransformation
import org.perses.alter.cxx.ReplaceCallExprTransformation
import org.perses.alter.cxx.ReplaceEarlyExitTransformation
import org.perses.alter.cxx.ReplaceFunctionDefWithDeclTransformation
import org.perses.alter.cxx.ReplaceGotoTransformation
import org.perses.alter.cxx.ReplaceOneLevelTypedefTypeTransformation
import org.perses.alter.cxx.ReplaceSimpleTypedefTransformation
import org.perses.alter.cxx.ReplaceUndefinedFunctionTransformation
import org.perses.alter.cxx.ReturnValueToZeroTransformation
import org.perses.alter.cxx.ReturnVoidTransformation
import org.perses.alter.cxx.SimpleInlinerTransformation
import org.perses.alter.cxx.SimplifyCallExprTransformation
import org.perses.alter.cxx.SimplifyCommaExprTransformation
import org.perses.alter.cxx.SimplifyIfTransformation
import org.perses.alter.cxx.SimplifyStructTransformation
import org.perses.alter.cxx.SimplifyStructUnionDeclTransformation
import org.perses.alter.cxx.SubscriptToDereferenceTransformation
import org.perses.alter.cxx.TypedefToTypeTransformation
import org.perses.alter.cxx.UnifyFunctionDeclTransformation
import org.perses.alter.cxx.UnionToStructTransformation
import org.perses.alter.cxx.UnwrapLoopTransformation
import org.perses.grammar.cpp.LanguageCpp
import org.perses.reduction.ReducerContext

/**
 * The C/C++ concrete [AbstractAlterReducer]: it supplies the ordered list of
 * CDT-based transformations to apply during reduction. Its annotation lives in
 * [AlterCxxReducerAnnotation].
 */
class AlterCxxReducer(
  reducerContext: ReducerContext,
) : AbstractAlterReducer(AlterCxxReducerAnnotation, reducerContext) {
  private val dialect = cdtDialectOf(reducerContext)

  // Ordered roughly by CReduce priority (see creduce/creduce/creduce.in):
  //   replace-function-def-with-decl is an initial-phase pass (first_pass_pri 3), run early as a
  //   big lever; the rest follow their pass_clang MAIN-phase order -- aggregate-to-scalar pri 201,
  //   param-to-global 203, param-to-local 204, remove-nested-function 205, union-to-struct 208,
  //   return-void 212, simple-inliner 213, reduce-pointer-level 214, lift-assignment-expr 215,
  //   copy-propagation 216, callexpr-to-value 217,
  //   replace-callexpr 218, simplify-callexpr (initial-phase first_pass_pri 51), remove-unused-var 220,
  //   remove-unused-function 220, remove-unused-enum-member 221, remove-enum-member-value
  //   (initial-phase first_pass_pri 52), simplify-if 224, reduce-array-dim 225, reduce-array-size 226,
  //   move-function-body 227, simplify-comma-expr 228,
  //   replace-simple-typedef (~TypedefToType) 230, replace-one-level-typedef-type 232,
  //   remove-unused-field 233, empty-struct-to-int 248,
  //   remove-pointer 249, reduce-pointer-pairs 250, remove-array 251, remove-addr-taken 252,
  //   simplify-struct 253,
  //   replace-undefined-function 254,
  //   replace-array-index-var 255, replace-array-access-with-index 256,
  //   local-to-global 9500 (deliberately late, expensive).
  //
  // TypedefToType is //alter's pre-existing equivalent of replace-simple-typedef and is scheduled at
  // the same (~230) slot, just before the literal replace-simple-typedef and replace-one-level-
  // typedef-type ports; since it rewrites every typedef use first, those two are usually preempted
  // (see the integration BUILD note).
  // The remaining passes are CReduce cleanup-only passes (last_pass_pri), placed last after the
  // size-reducing passes: rename-fun 207, rename-param 209, rename-var 210, combine-global-var 990,
  // combine-local-var 991, simplify-struct-union-decl 992, move-global-var 993, unify-function-decl 994.
  //
  // BinOpSimplificationTransformation is implemented and tested but intentionally not scheduled here:
  // it grows the program (it introduces a temporary), and CReduce likewise disables binop-simplification
  // by default (its descriptor is commented out in creduce.in).
  //
  // GlobalToLocalTransformation is not scheduled here either: it makes some programs smaller and others
  // larger, and local-to-global can move its variables back out. See
  // https://github.com/chengniansun/perses-private/issues/1061
  override val transformations: ImmutableList<out FileBasedProgramTransformation> =
    ImmutableList.of(
      ReplaceFunctionDefWithDeclTransformation(dialect),
      AggregateToScalarTransformation(dialect),
      ParamToGlobalTransformation(dialect),
      ParamToLocalTransformation(dialect),
      RemoveNestedFunctionTransformation(dialect),
      UnionToStructTransformation(dialect),
      ReturnVoidTransformation(dialect),
      SimpleInlinerTransformation(dialect),
      ReducePointerLevelTransformation(dialect),
      LiftAssignmentExprTransformation(dialect),
      // Not a CReduce pass; after lift-assignment-expr, which turns `return x = e;` into the
      // `x = e; return x;` it shortens.
      AssignmentToReturnTransformation(dialect),
      // Not a CReduce pass; after assignment-to-return, which creates more returns.
      ReturnValueToZeroTransformation(dialect),
      // Not a CReduce pass; after lift-assignment-expr, whose hoisted `x = e;` it can fold, and before
      // copy-propagation, which can then propagate the new initializer.
      FoldAssignmentIntoDeclarationTransformation(dialect),
      CopyPropagationTransformation(dialect),
      // Not a CReduce pass; the compound-expression copies copy-propagation leaves out.
      ExpressionPropagationTransformation(dialect),
      // Not a CReduce pass; it covers the initializer-list copies copy-propagation leaves out.
      CompoundLiteralPropagationTransformation(dialect),
      CallExprToValueTransformation(dialect),
      ReplaceCallExprTransformation(dialect),
      SimplifyCallExprTransformation(dialect),
      RemoveUnusedVarTransformation(dialect),
      // Not a CReduce pass; it runs just before remove-unused-function, which deletes the function
      // whose last reference it redirected.
      RedirectFunctionReferenceTransformation(dialect),
      RemoveUnusedFunctionTransformation(dialect),
      // Not a CReduce pass; after remove-unused-function so only functions still in use compete.
      PromoteFunctionToMainTransformation(dialect),
      RemoveUnusedEnumMemberTransformation(dialect),
      RemoveEnumMemberValueTransformation(dialect),
      SimplifyIfTransformation(dialect),
      ReduceArrayDimTransformation(dialect),
      ReduceArraySizeTransformation(dialect),
      MoveFunctionBodyTransformation(dialect),
      SimplifyCommaExprTransformation(dialect),
      // Not a CReduce pass; feeds compound-assignment-to-increment: `x = x + 1`, `x += 1`, `x++`.
      AssignmentToCompoundAssignmentTransformation(dialect),
      // Not a CReduce pass; a one-token peephole beside the other expression simplifications.
      CompoundAssignmentToIncrementTransformation(dialect),
      // Not a CReduce pass; before the two loop-header passes, which matter only if the loop stays.
      UnwrapLoopTransformation(dialect),
      // Not a CReduce pass; after unwrap-loop, which creates `goto`s.
      ReplaceGotoTransformation(dialect),
      // Not a CReduce pass; after compound-assignment-to-increment, whose `i++` its step must be, and
      // before count-down-loop, as a counted-down loop has no bound to take the last value from.
      LoopToLastIterationTransformation(dialect),
      // Not a CReduce pass; after compound-assignment-to-increment, whose `i++` its step must be.
      CountDownLoopTransformation(dialect),
      // Not a CReduce pass; before for-to-while, which needs a loop without a step.
      MoveStepToLoopConditionTransformation(dialect),
      // Not a CReduce pass; a loop-header peephole beside count-down-loop.
      ForToWhileTransformation(dialect),
      // Not a CReduce pass; after unwrap-loop, which can remove a loop with a `break` altogether.
      MoveBreakToLoopConditionTransformation(dialect),
      // Not a CReduce pass; before merge-nested-ifs, as the rest of the block it puts under an `if` can
      // be another `if`.
      ReplaceEarlyExitTransformation(dialect),
      // Not a CReduce pass; before merge-nested-ifs, as `if (a) ; else if (b) s` turns into nested ones.
      RemoveEmptyThenBranchTransformation(dialect),
      // Not a CReduce pass; after remove-empty-then-branch, which can negate more conditions while the
      // branch is still `{}`.
      EmptyBlockToSemicolonTransformation(dialect),
      // Not a CReduce pass; before condition-to-negation, which can shrink the new `&&` further.
      MergeNestedIfsTransformation(dialect),
      // Not a CReduce pass; before condition-to-negation, which can shrink the `&&` or `||` further.
      ConditionalToLogicalTransformation(dialect),
      // Not a CReduce pass; after the loop passes, as count-down-loop needs the `i < n` of the loop.
      ConditionToNegationTransformation(dialect),
      // Not a CReduce pass; after condition-to-negation, which creates the `!` it removes.
      RemoveNegationFromConditionalTransformation(dialect),
      TypedefToTypeTransformation(dialect),
      ReplaceSimpleTypedefTransformation(dialect),
      ReplaceOneLevelTypedefTypeTransformation(dialect),
      // Not a CReduce pass; inlining a typedef above can expose `sizeof` of a built-in type.
      FoldBuiltinSizeofTransformation(dialect),
      // Not a CReduce pass; after fold-builtin-sizeof, which turns `sizeof` into a literal.
      FoldConstantExpressionTransformation(dialect),
      RemoveUnusedStructFieldTransformation(dialect),
      EmptyStructToIntTransformation(dialect),
      RemovePointerTransformation(dialect),
      ReducePointerPairsTransformation(dialect),
      RemoveArrayTransformation(dialect),
      RemoveAddrTakenTransformation(dialect),
      SimplifyStructTransformation(dialect),
      ReplaceUndefinedFunctionTransformation(dialect),
      ReplaceArrayIndexVarTransformation(dialect),
      ReplaceArrayAccessWithIndexTransformation(dialect),
      // Not a CReduce pass; after the array passes above, which look for `a[i]`.
      SubscriptToDereferenceTransformation(dialect),
      // local-to-global is deliberately late in CReduce (pri 9500, expensive).
      LocalToGlobalTransformation(dialect),
      // Cleanup-only passes, run last.
      RenameFunTransformation(dialect),
      RenameParamTransformation(dialect),
      RenameVarTransformation(dialect),
      CombineGlobalVarDeclTransformation(dialect),
      CombineLocalVarDeclTransformation(dialect),
      // Not a CReduce pass; after the two passes above, so that only different types are left.
      MergeDeclarationsAcrossTypesTransformation(dialect),
      // Not a CReduce pass; before simplify-struct-union-decl, which keeps the tag.
      InlineTagDefinitionTransformation(dialect),
      SimplifyStructUnionDeclTransformation(dialect),
      MoveGlobalVarTransformation(dialect),
      UnifyFunctionDeclTransformation(dialect),
      // Not a CReduce pass; last, as the declaration-merging passes above cannot reach into a loop header.
      MoveStatementIntoForHeaderTransformation(dialect),
    )
}

internal fun cdtDialectOf(reducerContext: ReducerContext): CdtDialect =
  if (reducerContext.configuration.canonicalParserFacade.language == LanguageCpp) {
    CdtDialect.CPP
  } else {
    CdtDialect.C
  }
