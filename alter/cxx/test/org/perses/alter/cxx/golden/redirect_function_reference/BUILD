load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "redirect_function_reference",
    golden_file = "redirect_function_reference.golden",
    input_files = ["redirect_function_reference.c"],
    transformation = "org.perses.alter.cxx.RedirectFunctionReferenceTransformation",
)

alter_transformation_golden_test(
    name = "redirect_function_reference_none",
    golden_file = "redirect_function_reference_none.golden",
    input_files = ["redirect_function_reference_none.c"],
    transformation = "org.perses.alter.cxx.RedirectFunctionReferenceTransformation",
)
