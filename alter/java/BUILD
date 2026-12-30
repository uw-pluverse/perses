load("@rules_java//java:defs.bzl", "java_library")

package(default_visibility = ["//visibility:public"])

# The Eclipse JDT (Java) front end, the analogue of //alter/cxx:cdt. The JDT DOM parser
# (org.eclipse.jdt.core) declares its Eclipse platform dependencies in its POM, so
# rules_jvm_external pulls the transitive runtime closure (org.eclipse.text, core.runtime, ...)
# automatically; we only need to export the top artifact.
java_library(
    name = "jdt",
    exports = [
        "@maven//:org_eclipse_jdt_org_eclipse_jdt_core",
    ],
)
