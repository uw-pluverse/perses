load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "replace_callexpr",
    golden_file = "replace_callexpr.golden",
    input_files = ["replace_callexpr.c"],
    transformation = "org.perses.astra.cxx.ReplaceCallExprTransformation",
)

astra_transformation_golden_test(
    name = "replace_callexpr_none",
    golden_file = "replace_callexpr_none.golden",
    input_files = ["replace_callexpr_none.c"],
    transformation = "org.perses.astra.cxx.ReplaceCallExprTransformation",
)
