load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "typedef_to_type",
    golden_file = "typedef_to_type.golden",
    input_files = ["typedef_to_type.c"],
    transformation = "org.perses.alter.cxx.TypedefToTypeTransformation",
)

alter_transformation_golden_test(
    name = "typedef_to_type_in_attribute",
    golden_file = "typedef_to_type_in_attribute.golden",
    input_files = ["//alter/cxx/test/org/perses/alter/cxx/golden/shared:typedef_in_attribute.c"],
    transformation = "org.perses.alter.cxx.TypedefToTypeTransformation",
)
