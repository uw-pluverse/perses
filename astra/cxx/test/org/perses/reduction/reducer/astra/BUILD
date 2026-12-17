load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

package(default_visibility = ["//visibility:public"])

kt_jvm_test(
    name = "AstraCxxReducerTest",
    srcs = [
        "AstraCxxReducerTest.kt",
    ],
    associates = [
        "//astra/cxx/src/org/perses/reduction/reducer/astra",
    ],
    data = [
        "//astra/test/org/perses/astra/reduction/reducer/astra:agentic_coded_transformation_fixtures",
    ],
    deps = [
        "//:truth",
        "//src/org/perses:perses_command_options",
        "//src/org/perses/program",
        "//test/org/perses/reduction:reducer_functional_test_base",
    ],
)
