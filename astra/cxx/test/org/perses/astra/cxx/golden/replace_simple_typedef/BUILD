load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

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
    name = "replace_simple_typedef_in_attribute",
    golden_file = "replace_simple_typedef_in_attribute.golden",
    input_files = ["//astra/cxx/test/org/perses/astra/cxx/golden/shared:typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.ReplaceSimpleTypedefTransformation",
)
