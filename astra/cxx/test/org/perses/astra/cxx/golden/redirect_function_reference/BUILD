load(
    "//astra/cxx/test/org/perses/astra/cxx:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "redirect_function_reference",
    golden_file = "redirect_function_reference.golden",
    input_files = ["redirect_function_reference.c"],
    transformation = "org.perses.astra.cxx.RedirectFunctionReferenceTransformation",
)

astra_transformation_golden_test(
    name = "redirect_function_reference_none",
    golden_file = "redirect_function_reference_none.golden",
    input_files = ["redirect_function_reference_none.c"],
    transformation = "org.perses.astra.cxx.RedirectFunctionReferenceTransformation",
)
