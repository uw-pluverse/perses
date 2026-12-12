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
package org.perses.reduction.reducer.astra

import com.google.common.collect.ImmutableList
import org.perses.astra.FileBasedProgramTransformation
import org.perses.astra.java.DropReceiverQualifierTransformation
import org.perses.astra.java.DropTrailingCallTransformation
import org.perses.astra.java.InlineLocalVariableTransformation
import org.perses.astra.java.MakeAbstractMethodConcreteTransformation
import org.perses.astra.java.MakeMethodVoidTransformation
import org.perses.astra.java.MethodToFieldTransformation
import org.perses.astra.java.MoveNestedTypeToTopLevelTransformation
import org.perses.astra.java.RemoveImplementedInterfaceTransformation
import org.perses.astra.java.RemoveMethodParameterTransformation
import org.perses.astra.java.RemoveModifierTransformation
import org.perses.astra.java.RemoveTypeParameterTransformation
import org.perses.astra.java.ReplaceDeclarationWithInitializerTransformation
import org.perses.astra.java.ReplaceExpressionWithDefaultTransformation
import org.perses.astra.java.ReplaceTypeWithSupertypeTransformation
import org.perses.reduction.ReducerContext

/**
 * The Java concrete [AbstractAstraReducer], the analogue of [AstraCxxReducer]: it supplies the
 * ordered list of JDT-based transformations to apply during reduction. Its annotation lives in
 * [AstraJavaReducerAnnotation].
 *
 * This currently carries a single scaffolding transformation; further clang_delta-style ports are
 * added here in CReduce priority order, exactly as in [AstraCxxReducer].
 */
class AstraJavaReducer(
  reducerContext: ReducerContext,
) : AbstractAstraReducer(AstraJavaReducerAnnotation, reducerContext) {
  override val transformations: ImmutableList<out FileBasedProgramTransformation> =
    ImmutableList.of(
      RemoveModifierTransformation(),
      RemoveMethodParameterTransformation(),
      RemoveTypeParameterTransformation(),
      MakeAbstractMethodConcreteTransformation(),
      RemoveImplementedInterfaceTransformation(),
      MoveNestedTypeToTopLevelTransformation(),
      ReplaceTypeWithSupertypeTransformation(),
      DropReceiverQualifierTransformation(),
      DropTrailingCallTransformation(),
      ReplaceDeclarationWithInitializerTransformation(),
      MakeMethodVoidTransformation(),
      ReplaceExpressionWithDefaultTransformation(),
      InlineLocalVariableTransformation(),
      MethodToFieldTransformation(),
    )
}
