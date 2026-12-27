load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "simplify_if",
    golden_file = "simplify_if.golden",
    input_files = ["simplify_if.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)

astra_transformation_golden_test(
    name = "simplify_if_braceless",
    golden_file = "simplify_if_braceless.golden",
    input_files = ["simplify_if_braceless.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)

astra_transformation_golden_test(
    name = "simplify_if_none",
    golden_file = "simplify_if_none.golden",
    input_files = ["simplify_if_none.c"],
    transformation = "org.perses.astra.cxx.SimplifyIfTransformation",
)
