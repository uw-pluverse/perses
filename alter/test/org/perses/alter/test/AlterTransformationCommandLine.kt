/*
 * Copyright (C) 2018-2026 University of Waterloo.
 *
 * This file is part of Perses.
 *
 * Perses is free software; you can redistribute it and/or modify it under the
 * terms of the GNU General Public License as published by the Free Software
 * Foundation; either version 3, or (at your option) any later version.
 *
 * Perses is distributed in the hope that it will be useful, but WITHOUT ANY
 * WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
 * FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with
 * Perses; see the file LICENSE.  If not see <http://www.gnu.org/licenses/>.
 */
package org.perses.alter.test

import com.beust.jcommander.Parameter
import com.beust.jcommander.converters.PathConverter
import com.google.common.collect.ImmutableMap
import org.perses.alter.FileBasedProgramTransformation
import org.perses.program.AbstractDataKind
import org.perses.program.AbstractReductionFile
import org.perses.program.BinaryReductionFile
import org.perses.reduction.crossfile.CrossFileProgramTransformation
import org.perses.util.FileSystemUtil
import org.perses.util.PersesDiffUtil
import org.perses.util.cmd.AbstractCommandLineFlagGroup
import org.perses.util.cmd.AbstractCommandOptions
import org.perses.util.cmd.AbstractMain
import org.perses.util.cmd.CommandLineProcessor
import org.perses.util.cmd.OutputOnlyFlagGroup
import java.nio.file.Path
import kotlin.io.path.readText
import kotlin.io.path.writeText

/**
 * Language-agnostic command-line driver that runs one //alter transformation on its input program(s)
 * and writes all of its variants to a single output file. It is the producer used by the golden-test
 * infrastructure (see `//alter/test:alter_golden_test.bzl`); each language's
 * `alter_transformation_command_line` binary combines this driver with that language's
 * transformations on the runtime classpath (loaded here by reflection), so a single driver serves
 * both C/C++ and Java.
 *
 * It handles both transformation kinds, dispatching on the interface the loaded class implements:
 * - a per-file [FileBasedProgramTransformation] runs on the single `--input` file;
 * - a cross-file [CrossFileProgramTransformation] runs on the whole `--input` set (the flag is
 *   repeated once per file). A cross-file transformation maps a *set* of files to variant *sets*, but
 *   a golden is one document, so each set is flattened (every file under a `// ===== file: <name>`
 *   banner, in base-name order) and run through the same [serialize]. Building the file-set keys uses
 *   the language-neutral [BinaryReductionFile]/[AbstractDataKind.UnknownDataKind], so this driver
 *   stays language-agnostic; the JDT cross-file pass keys only off each file's base name.
 *
 * The output format is deterministic and human-readable: a header with the variant count, followed
 * by each variant delimited by a banner. Because the transformation enumerates a conceptual superset
 * of CReduce's opportunities, capturing the *full* variant list in a golden makes any dropped
 * opportunity show up as a diff.
 */
class AlterTransformationCommandLine(
  cmd: CommandOptions,
) : AbstractMain<AlterTransformationCommandLine.CommandOptions>(cmd) {
  override fun internalRun() {
    val inputFiles = cmd.inputFlags.inputFiles
    val transformation =
      Class.forName(cmd.transformationFlags.transformation).getConstructor().newInstance()

    val serialized =
      when (transformation) {
        is FileBasedProgramTransformation -> {
          require(inputFiles.size == 1) {
            "A per-file transformation takes exactly one --input file, got ${inputFiles.size}."
          }
          val sourceCode = inputFiles.single().readText()
          serialize(sourceCode, transformation.transform(sourceCode))
        }

        is CrossFileProgramTransformation -> {
          val inputs = readFileSet(inputFiles)
          serialize(flatten(inputs), transformation.transform(inputs).map { flatten(it) })
        }

        else ->
          error(
            "${transformation.javaClass.name} is neither a FileBasedProgramTransformation nor a " +
              "CrossFileProgramTransformation.",
          )
      }
    cmd.outputFlags.outputFile!!.writeText(serialized)
  }

  /**
   * Materializes each input into a fresh temp directory under its real base name (dropping a trailing
   * `.txt`, the golden-input convention, so a Java input parses as `.java`) and keys it by a
   * language-neutral [BinaryReductionFile] -- the cross-file passes resolve the set by base name, not
   * by data kind.
   */
  private fun readFileSet(
    inputFiles: List<Path>,
  ): ImmutableMap<AbstractReductionFile<*, *>, String> {
    val tempDir = FileSystemUtil.createTempDirForObject(this)
    val builder = ImmutableMap.builder<AbstractReductionFile<*, *>, String>()
    inputFiles.forEach { path ->
      val baseName = path.fileName.toString().removeSuffix(".txt")
      val materialized =
        FileSystemUtil.createDirsAndWriteText(
          tempDir.resolve(baseName),
          path.readText(),
        )
      val file = BinaryReductionFile(materialized, AbstractDataKind.UnknownDataKind)
      builder.put(file, materialized.readText())
    }
    return builder.build()
  }

  class CommandOptions : AbstractCommandOptions() {
    val inputFlags = registerFlags(MultiInputFlagGroup())
    val outputFlags = registerFlags(OutputOnlyFlagGroup())
    val transformationFlags = registerFlags(TransformationFlagGroup())

    class MultiInputFlagGroup : AbstractCommandLineFlagGroup(groupName = "Input") {
      @Parameter(
        names = ["--input"],
        required = true,
        description =
          "An input file. Pass once for a per-file transformation, or once per file of the set " +
            "for a cross-file transformation.",
        converter = PathConverter::class,
      )
      var inputFiles: MutableList<Path> = ArrayList()

      override fun validate() {
        require(inputFiles.isNotEmpty()) { "At least one --input file is required." }
      }
    }

    class TransformationFlagGroup :
      AbstractCommandLineFlagGroup(groupName = "Alter Transformation Control") {
      @Parameter(
        names = ["--transformation"],
        required = true,
        description = "Fully-qualified class name of the transformation.",
      )
      var transformation: String? = null

      override fun validate() {
        require(!transformation.isNullOrBlank()) { "A transformation class name is required." }
      }
    }
  }

  companion object {
    @JvmStatic
    fun main(args: Array<String>) {
      val processor =
        CommandLineProcessor(
          cmdCreator = { CommandOptions() },
          programName = AlterTransformationCommandLine::class.qualifiedName!!,
          args = args,
        )
      if (processor.process() == CommandLineProcessor.HelpRequestProcessingDecision.EXIT) {
        return
      }
      AlterTransformationCommandLine(processor.cmd).run()
    }

    /**
     * Flattens a whole-file-set variant into a single document: each file's content in base-name
     * order, under a banner naming the file. Base-name order (not map order) keeps the original and
     * every variant aligned, so the per-variant unified diff highlights only the real edits.
     */
    fun flatten(fileContents: Map<AbstractReductionFile<*, *>, String>): String =
      buildString {
        fileContents.entries
          .sortedBy { it.key.baseName }
          .forEach { (file, content) ->
            append("// ===== file: ").append(file.baseName).append(" =====\n")
            append(content)
            if (!content.endsWith("\n")) {
              append('\n')
            }
          }
      }

    fun serialize(
      originalCode: String,
      variants: List<String>,
    ): String {
      val builder = StringBuilder()
      builder.append("// number of variants: ").append(variants.size).append('\n')

      // The original program, shown once up front so each variant below can be read as a diff
      // against it.
      appendBanner(builder, "original program")
      builder.append(originalCode)
      if (!originalCode.endsWith("\n")) {
        builder.append('\n')
      }

      val originalLines = originalCode.split('\n')
      for ((index, variant) in variants.withIndex()) {
        val label = "variant ${index + 1} / ${variants.size}"
        appendBanner(builder, "$label (unified diff against the original)")
        // Highlight only what this transformation changed: a unified diff against the original, with a
        // few lines of context so each edit is easy to locate.
        val diff =
          PersesDiffUtil.unifiedDiff(
            originalLabel = "original",
            revisedLabel = label,
            originalLines = originalLines,
            revisedLines = variant.split('\n'),
            contextSize = DIFF_CONTEXT_SIZE,
          )
        if (diff.isEmpty()) {
          // A variant identical to the original (an edit that deletes nothing) has no diff to show.
          builder.append("// (no textual change)\n")
        } else {
          diff.forEach { builder.append(it).append('\n') }
        }
      }
      return builder.toString()
    }

    /** Two blank lines and a prominent three-line banner, so sections are easy to tell apart. */
    private fun appendBanner(
      builder: StringBuilder,
      title: String,
    ) {
      builder.append("\n\n")
      builder.append(BANNER).append('\n')
      builder.append("// ==================  ").append(title).append("  ==================\n")
      builder.append(BANNER).append('\n')
    }

    private const val DIFF_CONTEXT_SIZE = 3

    private const val BANNER =
      "// ============================================================"
  }
}
