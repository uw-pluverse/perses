load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "remove_method_parameter_across_files",
    golden_file = "remove_method_parameter_across_files.golden",
    input_files = [
        "RmpBase.java.txt",
        "RmpSub.java.txt",
        "RmpCaller.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveMethodParameterAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter_across_files_none",
    golden_file = "remove_method_parameter_across_files_none.golden",
    input_files = [
        "RmpNoneA.java.txt",
        "RmpNoneB.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveMethodParameterAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_override_across_files",
    golden_file = "remove_override_across_files.golden",
    input_files = [
        "RoafBase.java.txt",
        "RoafSub.java.txt",
        "RoafSub2.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveOverrideAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_override_across_files_none",
    golden_file = "remove_override_across_files_none.golden",
    input_files = [
        "RoafNoneA.java.txt",
        "RoafNoneB.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveOverrideAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_base_class_across_files",
    golden_file = "remove_base_class_across_files.golden",
    input_files = [
        "RbcBase.java.txt",
        "RbcSub.java.txt",
        "RbcSub2.java.txt",
        "RbcEmptyBase.java.txt",
        "RbcEmptySub.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveBaseClassAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_base_class_across_files_none",
    golden_file = "remove_base_class_across_files_none.golden",
    input_files = [
        "RbcNoneA.java.txt",
        "RbcNoneB.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveBaseClassAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter_across_files",
    golden_file = "remove_type_parameter_across_files.golden",
    input_files = [
        "RtpBox.java.txt",
        "RtpPair.java.txt",
        "RtpUser.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter_across_files_none",
    golden_file = "remove_type_parameter_across_files_none.golden",
    input_files = [
        "RtpNoneBox.java.txt",
        "RtpNoneOther.java.txt",
    ],
    transformation = "org.perses.astra.java.RemoveTypeParameterAcrossFilesTransformation",
)

astra_transformation_golden_test(
    name = "move_type_across_packages",
    golden_file = "move_type_across_packages.golden",
    input_files = [
        "MtapHelper.java.txt",
        "MtapUser.java.txt",
        "MtapUtil.java.txt",
        "MtapCaller.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeAcrossPackagesTransformation",
)

astra_transformation_golden_test(
    name = "move_type_across_packages_none",
    golden_file = "move_type_across_packages_none.golden",
    input_files = [
        "MtapNoneSame.java.txt",
        "MtapNoneUser.java.txt",
        "MtapNonePkg.java.txt",
        "MtapNonePkgUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeAcrossPackagesTransformation",
)

astra_transformation_golden_test(
    name = "move_type_to_referencing_file",
    golden_file = "move_type_to_referencing_file.golden",
    input_files = [
        "MttrfHelper.java.txt",
        "MttrfUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeToReferencingFileTransformation",
)

astra_transformation_golden_test(
    name = "move_type_to_referencing_file_none",
    golden_file = "move_type_to_referencing_file_none.golden",
    input_files = [
        "MttrfPublic.java.txt",
        "MttrfPublicUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeToReferencingFileTransformation",
)

astra_transformation_golden_test(
    name = "remove_modifier",
    golden_file = "remove_modifier.golden",
    input_files = ["remove_modifier.java.txt"],
    transformation = "org.perses.astra.java.RemoveModifierTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter",
    golden_file = "remove_method_parameter.golden",
    input_files = ["remove_method_parameter.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter_none",
    golden_file = "remove_method_parameter_none.golden",
    input_files = ["remove_method_parameter_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_method_parameter_override_family",
    golden_file = "remove_method_parameter_override_family.golden",
    input_files = ["remove_method_parameter_override_family.java.txt"],
    transformation = "org.perses.astra.java.RemoveMethodParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter",
    golden_file = "remove_type_parameter.golden",
    input_files = ["remove_type_parameter.java.txt"],
    transformation = "org.perses.astra.java.RemoveTypeParameterTransformation",
)

astra_transformation_golden_test(
    name = "remove_type_parameter_none",
    golden_file = "remove_type_parameter_none.golden",
    input_files = ["remove_type_parameter_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveTypeParameterTransformation",
)

astra_transformation_golden_test(
    name = "make_abstract_method_concrete",
    golden_file = "make_abstract_method_concrete.golden",
    input_files = ["make_abstract_method_concrete.java.txt"],
    transformation = "org.perses.astra.java.MakeAbstractMethodConcreteTransformation",
)

astra_transformation_golden_test(
    name = "make_abstract_method_concrete_none",
    golden_file = "make_abstract_method_concrete_none.golden",
    input_files = ["make_abstract_method_concrete_none.java.txt"],
    transformation = "org.perses.astra.java.MakeAbstractMethodConcreteTransformation",
)

astra_transformation_golden_test(
    name = "remove_implemented_interface",
    golden_file = "remove_implemented_interface.golden",
    input_files = ["remove_implemented_interface.java.txt"],
    transformation = "org.perses.astra.java.RemoveImplementedInterfaceTransformation",
)

astra_transformation_golden_test(
    name = "remove_implemented_interface_none",
    golden_file = "remove_implemented_interface_none.golden",
    input_files = ["remove_implemented_interface_none.java.txt"],
    transformation = "org.perses.astra.java.RemoveImplementedInterfaceTransformation",
)

astra_transformation_golden_test(
    name = "move_nested_type_to_top_level",
    golden_file = "move_nested_type_to_top_level.golden",
    input_files = ["move_nested_type_to_top_level.java.txt"],
    transformation = "org.perses.astra.java.MoveNestedTypeToTopLevelTransformation",
)

astra_transformation_golden_test(
    name = "move_nested_type_to_top_level_none",
    golden_file = "move_nested_type_to_top_level_none.golden",
    input_files = ["move_nested_type_to_top_level_none.java.txt"],
    transformation = "org.perses.astra.java.MoveNestedTypeToTopLevelTransformation",
)

astra_transformation_golden_test(
    name = "replace_type_with_supertype",
    golden_file = "replace_type_with_supertype.golden",
    input_files = ["replace_type_with_supertype.java.txt"],
    transformation = "org.perses.astra.java.ReplaceTypeWithSupertypeTransformation",
)

astra_transformation_golden_test(
    name = "replace_type_with_supertype_none",
    golden_file = "replace_type_with_supertype_none.golden",
    input_files = ["replace_type_with_supertype_none.java.txt"],
    transformation = "org.perses.astra.java.ReplaceTypeWithSupertypeTransformation",
)

astra_transformation_golden_test(
    name = "make_method_void",
    golden_file = "make_method_void.golden",
    input_files = ["make_method_void.java.txt"],
    transformation = "org.perses.astra.java.MakeMethodVoidTransformation",
)

astra_transformation_golden_test(
    name = "make_method_void_none",
    golden_file = "make_method_void_none.golden",
    input_files = ["make_method_void_none.java.txt"],
    transformation = "org.perses.astra.java.MakeMethodVoidTransformation",
)

astra_transformation_golden_test(
    name = "drop_receiver_qualifier",
    golden_file = "drop_receiver_qualifier.golden",
    input_files = ["drop_receiver_qualifier.java.txt"],
    transformation = "org.perses.astra.java.DropReceiverQualifierTransformation",
)

astra_transformation_golden_test(
    name = "drop_receiver_qualifier_none",
    golden_file = "drop_receiver_qualifier_none.golden",
    input_files = ["drop_receiver_qualifier_none.java.txt"],
    transformation = "org.perses.astra.java.DropReceiverQualifierTransformation",
)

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

astra_transformation_golden_test(
    name = "drop_trailing_call",
    golden_file = "drop_trailing_call.golden",
    input_files = ["drop_trailing_call.java.txt"],
    transformation = "org.perses.astra.java.DropTrailingCallTransformation",
)

astra_transformation_golden_test(
    name = "drop_trailing_call_none",
    golden_file = "drop_trailing_call_none.golden",
    input_files = ["drop_trailing_call_none.java.txt"],
    transformation = "org.perses.astra.java.DropTrailingCallTransformation",
)

astra_transformation_golden_test(
    name = "replace_expression_with_default",
    golden_file = "replace_expression_with_default.golden",
    input_files = ["replace_expression_with_default.java.txt"],
    transformation = "org.perses.astra.java.ReplaceExpressionWithDefaultTransformation",
)

astra_transformation_golden_test(
    name = "replace_expression_with_default_none",
    golden_file = "replace_expression_with_default_none.golden",
    input_files = ["replace_expression_with_default_none.java.txt"],
    transformation = "org.perses.astra.java.ReplaceExpressionWithDefaultTransformation",
)

astra_transformation_golden_test(
    name = "inline_local_variable",
    golden_file = "inline_local_variable.golden",
    input_files = ["inline_local_variable.java.txt"],
    transformation = "org.perses.astra.java.InlineLocalVariableTransformation",
)

astra_transformation_golden_test(
    name = "inline_local_variable_none",
    golden_file = "inline_local_variable_none.golden",
    input_files = ["inline_local_variable_none.java.txt"],
    transformation = "org.perses.astra.java.InlineLocalVariableTransformation",
)

astra_transformation_golden_test(
    name = "method_to_field",
    golden_file = "method_to_field.golden",
    input_files = ["method_to_field.java.txt"],
    transformation = "org.perses.astra.java.MethodToFieldTransformation",
)

astra_transformation_golden_test(
    name = "method_to_field_none",
    golden_file = "method_to_field_none.golden",
    input_files = ["method_to_field_none.java.txt"],
    transformation = "org.perses.astra.java.MethodToFieldTransformation",
)
