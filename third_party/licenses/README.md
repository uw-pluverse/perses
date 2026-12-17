# License texts for THIRD_PARTY_LICENSES

`scripts/generate_third_party_licenses.py` reads these when the bundled code
does not carry the text itself.

- `Apache-2.0.txt`, `LGPL-2.1.txt`: the canonical license texts, copied from
  Ubuntu's `/usr/share/common-licenses/`. One copy covers every library under
  the license.
- `EPL-2.0.txt`: the canonical text of the Eclipse Public License 2.0, the
  `LICENSE` file in `eclipse-cdt-core-8.4.0.202401242025_1-sources.jar`. Ubuntu
  does not ship this one.
- `maven/<groupId>/<artifactId>.txt`: the project's own LICENSE, for BSD and MIT
  libraries whose jars carry no license file. These licenses require the
  project's copyright line, so a generic text would not do. The script picks a
  file up by its path; a BSD or MIT library without one stops the script.

Where each `maven/` file came from, at the version Perses bundles:

| File | Source |
| --- | --- |
| `org.abego.treelayout/org.abego.treelayout.core.txt` | `org/abego/treelayout/doc-files/LICENSE.TXT` in `org.abego.treelayout.core-1.0.3-sources.jar` |
| `org.antlr/antlr4.txt`, `org.antlr/antlr4-runtime.txt` | https://github.com/antlr/antlr4/blob/4.13.2/LICENSE.txt |
| `org.antlr/antlr-runtime.txt` | https://github.com/antlr/antlr3/blob/3.5.3/tool/LICENSE.txt |
| `org.antlr/ST4.txt` | https://github.com/antlr/stringtemplate4/blob/ST4-4.3.4/LICENSE.txt |
| `org.checkerframework/checker-compat-qual.txt` | https://github.com/typetools/checker-framework/blob/checker-framework-2.5.3/LICENSE.txt |
| `org.commonmark/commonmark.txt` | https://github.com/commonmark/commonmark-java/blob/commonmark-parent-0.18.1/LICENSE.txt |
| `org.eclipse.lsp4j/org.eclipse.lsp4j.txt`, `org.eclipse.lsp4j/org.eclipse.lsp4j.jsonrpc.txt` | https://github.com/eclipse-lsp4j/lsp4j/blob/v0.24.0/LICENSE |

When one of these libraries is upgraded, compare its file with the new
version's LICENSE.
