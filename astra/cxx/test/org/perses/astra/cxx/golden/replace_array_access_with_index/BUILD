load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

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
