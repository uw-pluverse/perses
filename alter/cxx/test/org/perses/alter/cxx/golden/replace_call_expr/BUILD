load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "replace_callexpr",
    golden_file = "replace_callexpr.golden",
    input_files = ["replace_callexpr.c"],
    transformation = "org.perses.alter.cxx.ReplaceCallExprTransformation",
)

alter_transformation_golden_test(
    name = "replace_callexpr_none",
    golden_file = "replace_callexpr_none.golden",
    input_files = ["replace_callexpr_none.c"],
    transformation = "org.perses.alter.cxx.ReplaceCallExprTransformation",
)
