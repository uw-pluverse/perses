load(
    "//astra/java/test/org/perses/astra/java:astra_transformation_tests.bzl",
    "astra_transformation_golden_test",
)

package(default_visibility = ["//visibility:public"])

astra_transformation_golden_test(
    name = "move_type_across_packages",
    golden_file = "move_type_across_packages.golden",
    input_files = [
        "MtapHelper.java.txt",
        "MtapUser.java.txt",
        "MtapUtil.java.txt",
        "MtapCaller.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeAcrossPackagesTransformation",
)

astra_transformation_golden_test(
    name = "move_type_across_packages_none",
    golden_file = "move_type_across_packages_none.golden",
    input_files = [
        "MtapNoneSame.java.txt",
        "MtapNoneUser.java.txt",
        "MtapNonePkg.java.txt",
        "MtapNonePkgUser.java.txt",
    ],
    transformation = "org.perses.astra.java.MoveTypeAcrossPackagesTransformation",
)
