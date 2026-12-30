load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_simple_typedef",
    golden_file = "replace_simple_typedef.golden",
    input_files = ["replace_simple_typedef.c"],
    transformation = "org.perses.alter.cxx.ReplaceSimpleTypedefTransformation",
)

alter_transformation_golden_test(
    name = "replace_simple_typedef_none",
    golden_file = "replace_simple_typedef_none.golden",
    input_files = ["replace_simple_typedef_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceSimpleTypedefTransformation",
)

alter_transformation_golden_test(
    name = "replace_simple_typedef_in_attribute",
    golden_file = "replace_simple_typedef_in_attribute.golden",
    input_files = ["//alter/cxx/test/org/perses/alter/cxx/golden/shared:typedef_in_attribute.c"],
    transformation = "org.perses.alter.cxx.ReplaceSimpleTypedefTransformation",
)
