load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_array_access_with_index",
    golden_file = "replace_array_access_with_index.golden",
    input_files = ["replace_array_access_with_index.c"],
    transformation = "org.perses.alter.cxx.ReplaceArrayAccessWithIndexTransformation",
)

alter_transformation_golden_test(
    name = "replace_array_access_with_index_none",
    golden_file = "replace_array_access_with_index_none.golden",
    input_files = ["replace_array_access_with_index_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceArrayAccessWithIndexTransformation",
)
