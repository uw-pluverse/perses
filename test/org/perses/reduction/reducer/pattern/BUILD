load("@io_bazel_rules_kotlin//kotlin:jvm.bzl", "kt_jvm_test")

kt_jvm_test(
    name = "FailedDeletionSkippingPropertyTesterTest",
    srcs = ["FailedDeletionSkippingPropertyTesterTest.kt"],
    associates = [
        "//src/org/perses/reduction/reducer/pattern",
    ],
    deps = [
        "//:guava",
        "//:truth",
        "//src/org/perses/grammar/c:language_kind",
        "//src/org/perses/listminimizer:interfaces",
        "//src/org/perses/reduction:node_container_for_list_minimizer",
        "//src/org/perses/reduction:property_test_result",
        "//src/org/perses/spartree",
        "//test/org/perses:test_util",
    ],
)

kt_jvm_test(
    name = "FailedDeletionsCacheTest",
    srcs = ["FailedDeletionsCacheTest.kt"],
    associates = [
        "//src/org/perses/reduction/reducer/pattern",
    ],
    deps = [
        "//:guava",
        "//:truth",
        "//src/org/perses/grammar/c:language_kind",
        "//test/org/perses:test_util",
    ],
)

kt_jvm_test(
    name = "LocalExhaustivePatternReducerTest",
    srcs = ["LocalExhaustivePatternReducerTest.kt"],
    associates = [
        "//src/org/perses/reduction/reducer/pattern",
    ],
    deps = [
        "//:guava",
        "//:truth",
        "//test/org/perses:test_util",
    ],
)
