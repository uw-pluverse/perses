load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simplify_struct",
    golden_file = "simplify_struct.golden",
    input_files = ["simplify_struct.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct_scalar",
    golden_file = "simplify_struct_scalar.golden",
    input_files = ["simplify_struct_scalar.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)

astra_transformation_golden_test(
    name = "simplify_struct_none",
    golden_file = "simplify_struct_none.golden",
    input_files = ["simplify_struct_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyStructTransformation",
)
