load("@rules_java//java:defs.bzl", "java_binary")

package(default_visibility = ["//visibility:public"])

java_binary(
    name = "perses_java",
    jvm_flags = ["-ea"],
    main_class = "org.perses.reduction.reducer.astra.MainJava",
    runtime_deps = [
        "//astra/java/src/org/perses/reduction/reducer/astra:perses_java_lib",
    ],
)
