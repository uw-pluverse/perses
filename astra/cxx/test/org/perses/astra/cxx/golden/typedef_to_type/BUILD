load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "typedef_to_type",
    golden_file = "typedef_to_type.golden",
    input_files = ["typedef_to_type.c"],
    transformation = "org.perses.astra.cxx.TypedefToTypeTransformation",
)

astra_transformation_golden_test(
    name = "typedef_to_type_in_attribute",
    golden_file = "typedef_to_type_in_attribute.golden",
    input_files = ["//astra/cxx/test/org/perses/astra/cxx/golden/shared:typedef_in_attribute.c"],
    transformation = "org.perses.astra.cxx.TypedefToTypeTransformation",
)
