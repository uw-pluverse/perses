load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "simplify_if",
    golden_file = "simplify_if.golden",
    input_files = ["simplify_if.c"],
    transformation = "org.perses.alter.cxx.SimplifyIfTransformation",
)

alter_transformation_golden_test(
    name = "simplify_if_braceless",
    golden_file = "simplify_if_braceless.golden",
    input_files = ["simplify_if_braceless.c"],
    transformation = "org.perses.alter.cxx.SimplifyIfTransformation",
)

alter_transformation_golden_test(
    name = "simplify_if_none",
    golden_file = "simplify_if_none.golden",
    input_files = ["simplify_if_none.c"],
    transformation = "org.perses.alter.cxx.SimplifyIfTransformation",
)
