load(
    "//alter/cxx/test/org/perses/alter/cxx:alter_transformation_tests.bzl",
    "alter_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

alter_transformation_golden_test(
    name = "subscript_to_dereference",
    golden_file = "subscript_to_dereference.golden",
    input_files = ["subscript_to_dereference.c"],
    transformation = "org.perses.alter.cxx.SubscriptToDereferenceTransformation",
)

alter_transformation_golden_test(
    name = "subscript_to_dereference_none",
    golden_file = "subscript_to_dereference_none.golden",
    input_files = ["subscript_to_dereference_none.c"],
    transformation = "org.perses.alter.cxx.SubscriptToDereferenceTransformation",
)
