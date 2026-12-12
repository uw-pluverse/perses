load("@rules_java//java:defs.bzl", "java_binary")

package(default_visibility = ["//visibility:public"])

java_binary(
    name = "perses_cxx",
    jvm_flags = ["-ea"],
    main_class = "org.perses.reduction.reducer.astra.MainCxx",
    runtime_deps = [
        "//astra/cxx/src/org/perses/reduction/reducer/astra:perses_cxx_lib",
    ],
)
