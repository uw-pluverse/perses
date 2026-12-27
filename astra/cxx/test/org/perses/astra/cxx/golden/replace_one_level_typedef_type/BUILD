load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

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
    name = "replace_one_level_typedef_type_in_attribute",
    golden_file = "replace_one_level_typedef_type_in_attribute.golden",
    input_files = ["//astra/cxx/test/org/perses/astra/cxx/golden/shared:typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.ReplaceOneLevelTypedefTypeTransformation",
)
