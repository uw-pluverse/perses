#!/usr/bin/env python3
"""Generates THIRD_PARTY_LICENSES for perses_deploy.jar.

The file lists every third-party library that Bazel merges into
//src/org/perses:perses_deploy.jar, with the license Perses uses it under,
followed by the license and notice texts those licenses require to ship with
the binary. The deploy jar cannot carry these texts by itself: when Bazel
merges jars it keeps only the first META-INF/LICENSE, META-INF/NOTICE,
LICENSE, ... it meets, so every other library's copy is silently dropped.

  scripts/generate_third_party_licenses.py           # rewrite THIRD_PARTY_LICENSES
  scripts/generate_third_party_licenses.py --check   # exit 1 if it is stale

The libraries come from `bazel query --noimplicit_deps` over
//src/org/perses:perses: every jvm_import (Maven) and java_import (vendored
jar) it depends on. The query cannot see the two jars that toolchains add to
the binary, the protobuf runtime (added by java_proto_library) and rules_kotlin's
own kotlin-stdlib, so those are listed in TOOLCHAIN_LIBRARIES. Without
--noimplicit_deps the query would instead also return build-only tools (KSP,
rules_jvm_external's tools) that never reach the jar. To catch whatever the
query misses next, the script checks that every class in the built deploy jar
belongs to Perses or to a listed library.

Each library must have an entry in MAVEN_LIBRARIES, VENDORED_LIBRARIES or
TOOLCHAIN_LIBRARIES: a new or renamed dependency stops the script until its
license has been looked up and recorded, rather than slipping into a release
unrecorded.
"""

import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import xml.etree.ElementTree as ElementTree
import zipfile
from dataclasses import dataclass
from typing import Dict, List, Optional, Set, Tuple

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LICENSE_TEXT_DIR = 'third_party/licenses'
DEFAULT_OUTPUT = 'THIRD_PARTY_LICENSES'
BINARY_TARGET = '//src/org/perses:perses'
DEPLOY_JAR_TARGET = '//src/org/perses:perses_deploy.jar'
DEPLOY_JAR_PATH = 'bazel-bin/src/org/perses/perses_deploy.jar'
PROJECT_CLASS_PREFIX = 'org/perses/'


@dataclass(frozen=True)
class License:
    name: str
    # The license text, for licenses whose text is the same for every project.
    # None for licenses (BSD, MIT, ...) whose required text includes each
    # project's own copyright line, which must come from the project.
    canonical_text: Optional[str] = None


LICENSES: Dict[str, License] = {
    'Apache-2.0': License('Apache License 2.0', 'Apache-2.0.txt'),
    'BSD-2-Clause': License('BSD 2-Clause License'),
    'BSD-3-Clause': License('BSD 3-Clause License'),
    'LGPL-2.1-or-later': License(
        'GNU Lesser General Public License v2.1 or later', 'LGPL-2.1.txt'),
    'MIT': License('MIT License'),
    'Unicode-DFS-2016': License('Unicode License Agreement - Data Files and Software'),
}

# How license names in POM files map to the SPDX ids above. Used only to
# cross-check MAVEN_LIBRARIES against what each POM declares.
POM_LICENSE_PATTERNS: List[Tuple[str, str]] = [
    (r'apache', 'Apache-2.0'),
    (r'lesser general public license.*2\.1', 'LGPL-2.1-or-later'),
    (r'eclipse public license.*2\.0', 'EPL-2.0'),
    (r'general public license.*classpath exception', 'GPL-2.0-with-classpath-exception'),
    (r'\bmit\b', 'MIT'),
    (r'bsd 2|simplified bsd', 'BSD-2-Clause'),
    (r'bsd', 'BSD-3-Clause'),
    (r'unicode|icu', 'Unicode-DFS-2016'),
]


@dataclass(frozen=True)
class Library:
    license: str
    # A file under third_party/licenses holding the project's own license text,
    # for projects whose jars carry no license file.
    text: Optional[str] = None
    # Where `text` was copied from, so it can be re-checked on an upgrade.
    text_source: Optional[str] = None
    # Why the license differs from the POM, or which option of a
    # multi-licensed library Perses relies on.
    note: Optional[str] = None
    # The POM declares licenses that do not include `license`, and `note`
    # explains why `license` is right anyway.
    pom_disagrees: bool = False


MAVEN_LIBRARIES: Dict[str, Library] = {
    'com.fasterxml.jackson.core:jackson-annotations': Library('Apache-2.0'),
    'com.fasterxml.jackson.core:jackson-core': Library('Apache-2.0'),
    'com.fasterxml.jackson.core:jackson-databind': Library('Apache-2.0'),
    'com.fasterxml.jackson.dataformat:jackson-dataformat-csv': Library('Apache-2.0'),
    'com.fasterxml.jackson.dataformat:jackson-dataformat-yaml': Library('Apache-2.0'),
    'com.fasterxml.jackson.datatype:jackson-datatype-guava': Library('Apache-2.0'),
    'com.fasterxml.jackson.module:jackson-module-kotlin': Library('Apache-2.0'),
    'com.github.ben-manes.caffeine:caffeine': Library('Apache-2.0'),
    'com.google.code.gson:gson': Library('Apache-2.0'),
    'com.google.errorprone:error_prone_annotations': Library('Apache-2.0'),
    'com.google.flogger:flogger': Library('Apache-2.0'),
    'com.google.flogger:flogger-system-backend': Library('Apache-2.0'),
    'com.google.guava:failureaccess': Library('Apache-2.0'),
    'com.google.guava:guava': Library('Apache-2.0'),
    'com.google.guava:listenablefuture': Library('Apache-2.0'),
    'com.google.j2objc:j2objc-annotations': Library('Apache-2.0'),
    'com.ibm.icu:icu4j': Library('Unicode-DFS-2016'),
    'io.arrow-kt:arrow-annotations-jvm': Library('Apache-2.0'),
    'io.arrow-kt:arrow-atomic-jvm': Library('Apache-2.0'),
    'io.arrow-kt:arrow-autoclose-jvm': Library('Apache-2.0'),
    'io.arrow-kt:arrow-core': Library('Apache-2.0'),
    'io.arrow-kt:arrow-core-jvm': Library('Apache-2.0'),
    'io.arrow-kt:arrow-fx-coroutines': Library('Apache-2.0'),
    'io.arrow-kt:arrow-fx-coroutines-jvm': Library('Apache-2.0'),
    'it.unimi.dsi:fastutil': Library('Apache-2.0'),
    'me.lemire.integercompression:JavaFastPFOR': Library('Apache-2.0'),
    'org.abego.treelayout:org.abego.treelayout.core': Library(
        'BSD-3-Clause',
        text='treelayout-LICENSE.txt',
        text_source='org/abego/treelayout/doc-files/LICENSE.TXT in '
        'org.abego.treelayout.core-1.0.3-sources.jar'),
    'org.antlr:ST4': Library(
        'BSD-3-Clause',
        text='stringtemplate4-LICENSE.txt',
        text_source='https://github.com/antlr/stringtemplate4/blob/ST4-4.3.4/LICENSE.txt'),
    'org.antlr:antlr-runtime': Library(
        'BSD-3-Clause',
        text='antlr3-LICENSE.txt',
        text_source='https://github.com/antlr/antlr3/blob/3.5.3/tool/LICENSE.txt'),
    'org.antlr:antlr4': Library(
        'BSD-3-Clause',
        text='antlr4-LICENSE.txt',
        text_source='https://github.com/antlr/antlr4/blob/4.13.2/LICENSE.txt'),
    'org.antlr:antlr4-runtime': Library(
        'BSD-3-Clause',
        text='antlr4-LICENSE.txt',
        text_source='https://github.com/antlr/antlr4/blob/4.13.2/LICENSE.txt'),
    'org.apache.commons:commons-csv': Library('Apache-2.0'),
    'org.apache.commons:commons-exec': Library('Apache-2.0'),
    'org.apache.commons:commons-lang3': Library('Apache-2.0'),
    'org.apache.commons:commons-text': Library('Apache-2.0'),
    'org.checkerframework:checker-compat-qual': Library(
        'MIT',
        text='checker-framework-LICENSE.txt',
        text_source='https://github.com/typetools/checker-framework/blob/'
        'checker-framework-2.5.3/LICENSE.txt',
        note='Offered under GPL-2.0 with the Classpath Exception or MIT; '
        'Perses uses it under MIT, which the upstream LICENSE.txt applies to '
        'the annotation (qual) files this jar contains.'),
    'org.commonmark:commonmark': Library(
        'BSD-2-Clause',
        text='commonmark-java-LICENSE.txt',
        text_source='https://github.com/commonmark/commonmark-java/blob/'
        'commonmark-parent-0.18.1/LICENSE.txt'),
    'org.eclipse.lsp4j:org.eclipse.lsp4j': Library(
        'BSD-3-Clause',
        text='lsp4j-LICENSE.txt',
        text_source='https://github.com/eclipse-lsp4j/lsp4j/blob/v0.24.0/LICENSE',
        note='Offered under EPL-2.0 or the Eclipse Distribution License 1.0 '
        '(BSD-3-Clause), per the SPDX headers of its sources; Perses uses it '
        'under the latter. The POM lists only EPL-2.0, and the about.html in '
        'the jar is a stale EPL-1.0 template.',
        pom_disagrees=True),
    'org.eclipse.lsp4j:org.eclipse.lsp4j.jsonrpc': Library(
        'BSD-3-Clause',
        text='lsp4j-LICENSE.txt',
        text_source='https://github.com/eclipse-lsp4j/lsp4j/blob/v0.24.0/LICENSE',
        note='See org.eclipse.lsp4j:org.eclipse.lsp4j.',
        pom_disagrees=True),
    'org.jcommander:jcommander': Library('Apache-2.0'),
    'org.jetbrains:annotations': Library('Apache-2.0'),
    'org.jetbrains.kotlin:kotlin-reflect': Library('Apache-2.0'),
    'org.jetbrains.kotlin:kotlin-stdlib': Library('Apache-2.0'),
    'org.jetbrains.kotlin:kotlin-stdlib-jdk7': Library('Apache-2.0'),
    'org.jetbrains.kotlin:kotlin-stdlib-jdk8': Library('Apache-2.0'),
    'org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm': Library('Apache-2.0'),
    'org.jgrapht:jgrapht-core': Library(
        'LGPL-2.1-or-later',
        note='Offered under EPL-2.0 or LGPL-2.1-or-later; Perses uses it under '
        'LGPL-2.1-or-later.'),
    'org.jheaps:jheaps': Library('Apache-2.0'),
    'org.jspecify:jspecify': Library('Apache-2.0'),
    'org.yaml:snakeyaml': Library('Apache-2.0'),
}


@dataclass(frozen=True)
class VendoredLibrary:
    name: str
    version: str
    library: Library


# Keyed by the java_import label.
VENDORED_LIBRARIES: Dict[str, VendoredLibrary] = {
    '//third_party/memory_measurer:object_explorer': VendoredLibrary(
        'object-explorer (memory-measurer)', 'unversioned',
        Library('Apache-2.0',
                text='../memory_measurer/LICENSE.txt',
                text_source='third_party/memory_measurer/LICENSE.txt')),
}


@dataclass(frozen=True)
class ToolchainLibrary:
    name: str
    # Matched against the directory names under <output_base>/external.
    repository_pattern: str
    library: Library
    # The classes it puts in the deploy jar; at least one must be present, so
    # an entry that stops applying is noticed.
    class_prefix: str
    # A jar in the repository whose manifest gives the version; without it the
    # version is read from the repository's MODULE.bazel.
    versioned_jar: Optional[str] = None
    # A file in the repository holding the license text.
    repository_text: Optional[str] = None


TOOLCHAIN_LIBRARIES: List[ToolchainLibrary] = [
    ToolchainLibrary(
        'Protocol Buffers (protobuf-java)',
        r'^protobuf\+$',
        Library('BSD-3-Clause'),
        class_prefix='com/google/protobuf/',
        repository_text='LICENSE'),
    # Also on the classpath as Maven's kotlin-stdlib; the deploy jar keeps
    # whichever copy of each class it meets first, so both are listed.
    ToolchainLibrary(
        'Kotlin standard library (bundled with rules_kotlin)',
        r'^rules_kotlin\+\+.*com_github_jetbrains_kotlin_git$',
        Library('Apache-2.0'),
        class_prefix='kotlin/',
        versioned_jar='lib/kotlin-stdlib.jar'),
]

# Matches LICENSE, NOTICE, COPYING and variants such as META-INF/LICENSE.txt or
# META-INF/FastDoubleParser-NOTICE. HTML is skipped: Eclipse jars carry an
# about.html template that does not reliably state the license (lsp4j's says
# EPL-1.0).
NOTICE_ENTRY_PATTERN = re.compile(
    r'(?i)(?:^|/)(?:[^/]*[-_.])?(?:license|licence|notice|copying)(?:[-_.][^/]*)?$')


class LicenseError(Exception):
    pass


@dataclass
class ResolvedLibrary:
    display_name: str
    version: str
    library: Library
    # (title, text) pairs.
    texts: List[Tuple[str, str]]
    jar_path: Optional[str] = None
    class_prefix: Optional[str] = None


def run(command: List[str]) -> str:
    return subprocess.run(command, cwd=ROOT, check=True, text=True,
                          stdout=subprocess.PIPE).stdout


def bazel_info(key: str) -> str:
    return run(['bazelisk', 'info', key]).strip()


def query_imports() -> List[dict]:
    output = run(['bazelisk', 'query', '--noimplicit_deps', '--output=streamed_jsonproto',
                  f"kind('jvm_import|java_import', deps({BINARY_TARGET}))"])
    rules = [json.loads(line)['rule'] for line in output.splitlines() if line.strip()]
    if not rules:
        raise LicenseError(f'bazel query found no imported jars under {BINARY_TARGET}.')
    return rules


def attribute(rule: dict, name: str):
    for entry in rule.get('attribute', []):
        if entry['name'] == name:
            return entry.get('stringValue', entry.get('stringListValue'))
    return None


def package_dir(rule: dict) -> str:
    return os.path.dirname(re.sub(r':\d+:\d+$', '', rule['location']))


def read_text(data: bytes) -> str:
    return data.decode('utf-8', errors='replace').replace('\r\n', '\n')


def notice_texts_in_jar(jar_path: str, label: str) -> List[Tuple[str, str]]:
    texts = []
    with zipfile.ZipFile(jar_path) as jar:
        for entry in sorted(jar.namelist()):
            if entry.endswith('/') or entry.endswith('.class') or entry.endswith('.html'):
                continue
            if NOTICE_ENTRY_PATTERN.search(entry):
                texts.append((f'{entry} from {label}', read_text(jar.read(entry))))
    return texts


def license_file(name: str) -> str:
    path = os.path.normpath(os.path.join(ROOT, LICENSE_TEXT_DIR, name))
    with open(path, encoding='utf-8') as f:
        return f.read()


def declared_text(library: Library, label: str) -> List[Tuple[str, str]]:
    texts = []
    if library.text:
        texts.append((f'{os.path.basename(library.text)} for {label}',
                      license_file(library.text)))
    canonical = LICENSES[library.license].canonical_text
    if canonical:
        texts.append((LICENSES[library.license].name, license_file(canonical)))
    return texts


def pom_licenses(pom_path: str) -> List[str]:
    if not os.path.exists(pom_path):
        return []
    root = ElementTree.parse(pom_path).getroot()
    namespace = root.tag[:root.tag.index('}') + 1] if root.tag.startswith('{') else ''
    names = root.findall(f'{namespace}licenses/{namespace}license/{namespace}name')
    return [name.text.strip() for name in names if name.text]


def spdx_of_pom_license(name: str) -> Optional[str]:
    for pattern, spdx in POM_LICENSE_PATTERNS:
        if re.search(pattern, name, re.IGNORECASE):
            return spdx
    return None


def check_against_pom(coordinates: str, library: Library, pom_path: str) -> None:
    names = pom_licenses(pom_path)
    if not names:
        # The license is inherited from a parent POM, which is not downloaded.
        return
    declared = set()
    for name in names:
        spdx = spdx_of_pom_license(name)
        if spdx is None:
            raise LicenseError(
                f'{coordinates}: the POM declares a license named {name!r} that '
                'POM_LICENSE_PATTERNS does not recognize. Look it up and add a pattern.')
        declared.add(spdx)
    if library.license not in declared and not library.pom_disagrees:
        raise LicenseError(
            f'{coordinates}: MAVEN_LIBRARIES says {library.license}, but the POM '
            f'declares {sorted(declared)}. The license may have changed with an '
            'upgrade: check it, then fix the entry (or set pom_disagrees with a note).')


def resolve_maven(rule: dict) -> ResolvedLibrary:
    group, artifact, version = attribute(rule, 'maven_coordinates').split(':')[:3]
    coordinates = f'{group}:{artifact}'
    library = MAVEN_LIBRARIES.get(coordinates)
    if library is None:
        raise LicenseError(
            f'{coordinates}:{version} is bundled in the deploy jar but has no entry in '
            'MAVEN_LIBRARIES. Look up its license and add one.')
    if library.license not in LICENSES:
        raise LicenseError(f'{coordinates}: unknown license {library.license}.')
    jar_path = os.path.join(package_dir(rule), attribute(rule, 'jar').split(':', 1)[1])
    check_against_pom(coordinates, library, os.path.splitext(jar_path)[0] + '.pom')
    label = f'{coordinates}:{version}'
    texts = notice_texts_in_jar(jar_path, label) + declared_text(library, label)
    return ResolvedLibrary(coordinates, version, library, texts, jar_path=jar_path)


def resolve_vendored(rule: dict, vendored: VendoredLibrary) -> ResolvedLibrary:
    jars = attribute(rule, 'jars') or []
    if len(jars) != 1:
        raise LicenseError(f'{rule["name"]}: expected exactly one jar, found {jars}.')
    jar_path = os.path.join(package_dir(rule), jars[0].split(':', 1)[1])
    texts = notice_texts_in_jar(jar_path, vendored.name)
    texts += declared_text(vendored.library, vendored.name)
    return ResolvedLibrary(vendored.name, vendored.version, vendored.library, texts,
                           jar_path=jar_path)


def jar_version(jar_path: str) -> str:
    with zipfile.ZipFile(jar_path) as jar:
        try:
            manifest = read_text(jar.read('META-INF/MANIFEST.MF'))
        except KeyError:
            return 'unversioned'
    match = re.search(r'^Implementation-Version:\s*(\S+)', manifest, re.MULTILINE)
    return match.group(1) if match else 'unversioned'


def repository_version(repository: str) -> str:
    module_file = os.path.join(repository, 'MODULE.bazel')
    if os.path.exists(module_file):
        with open(module_file, encoding='utf-8') as f:
            match = re.search(r'\bversion\s*=\s*"([^"]+)"', f.read())
        if match:
            return match.group(1)
    return 'unversioned'


def resolve_toolchain(entry: ToolchainLibrary, output_base: str) -> ResolvedLibrary:
    external = os.path.join(output_base, 'external')
    names = [n for n in sorted(os.listdir(external)) if re.search(entry.repository_pattern, n)]
    if len(names) != 1:
        raise LicenseError(
            f'{entry.name}: expected one external repository matching '
            f'{entry.repository_pattern!r}, found {names}. Bazel or the toolchain changed; '
            'update TOOLCHAIN_LIBRARIES.')
    repository = os.path.join(external, names[0])
    texts = []
    if entry.repository_text:
        with open(os.path.join(repository, entry.repository_text), encoding='utf-8') as f:
            texts.append((f'{entry.repository_text} for {entry.name}', f.read()))
    if entry.versioned_jar:
        jar_path = os.path.join(repository, entry.versioned_jar)
        version = jar_version(jar_path)
        texts += notice_texts_in_jar(jar_path, entry.name)
    else:
        version = repository_version(repository)
    texts += declared_text(entry.library, entry.name)
    return ResolvedLibrary(entry.name, version, entry.library, texts,
                           class_prefix=entry.class_prefix)


def is_project_label(label: str) -> bool:
    return label.startswith('//') and not label.startswith('//third_party/')


def resolve_libraries(rules: List[dict], output_base: str) -> List[ResolvedLibrary]:
    resolved: Dict[Tuple[str, str], ResolvedLibrary] = {}
    for rule in rules:
        label = rule['name']
        if attribute(rule, 'maven_coordinates'):
            library = resolve_maven(rule)
        elif label in VENDORED_LIBRARIES:
            library = resolve_vendored(rule, VENDORED_LIBRARIES[label])
        elif is_project_label(label):
            continue
        else:
            raise LicenseError(
                f'{label} is bundled in the deploy jar but has no entry in '
                'VENDORED_LIBRARIES. Look up its license and add one.')
        resolved.setdefault((library.display_name, library.version), library)
    for entry in TOOLCHAIN_LIBRARIES:
        library = resolve_toolchain(entry, output_base)
        resolved.setdefault((library.display_name, library.version), library)
    for library in resolved.values():
        if not library.texts:
            raise LicenseError(
                f'{library.display_name}: its jar has no license file and '
                f'{library.library.license} has no canonical text, so the copyright '
                'notice is missing. Add the project\'s LICENSE file under '
                f'{LICENSE_TEXT_DIR}/ and point the entry\'s `text` at it.')
    return sorted(resolved.values(), key=lambda l: (l.display_name.lower(), l.version))


def check_deploy_jar_is_covered(libraries: List[ResolvedLibrary]) -> None:
    known: Set[str] = set()
    prefixes = [PROJECT_CLASS_PREFIX]
    for library in libraries:
        if library.jar_path:
            with zipfile.ZipFile(library.jar_path) as jar:
                known.update(name for name in jar.namelist() if name.endswith('.class'))
        if library.class_prefix:
            prefixes.append(library.class_prefix)
    with zipfile.ZipFile(os.path.join(ROOT, DEPLOY_JAR_PATH)) as jar:
        classes = [name for name in jar.namelist() if name.endswith('.class')]
    for library in libraries:
        if library.class_prefix and not any(c.startswith(library.class_prefix) for c in classes):
            raise LicenseError(
                f'{library.display_name}: no class under {library.class_prefix} is in '
                f'{DEPLOY_JAR_PATH} any more. Remove it from TOOLCHAIN_LIBRARIES.')
    missing = sorted(c for c in classes
                     if c not in known and not c.startswith(tuple(prefixes)))
    if missing:
        sample = '\n  '.join(missing[:10])
        raise LicenseError(
            f'{len(missing)} classes in {DEPLOY_JAR_PATH} belong to no known library, so '
            f'their license is unknown. bazel query did not report the jar they come '
            f'from; find it and add it to TOOLCHAIN_LIBRARIES:\n  {sample}')


def normalize(text: str) -> str:
    lines = [line.rstrip() for line in text.replace('\r\n', '\n').split('\n')]
    return '\n'.join(lines).strip('\n') + '\n'


def render(libraries: List[ResolvedLibrary]) -> str:
    text_ids: Dict[str, int] = {}
    text_bodies: List[Tuple[str, str, List[str]]] = []

    def register(title: str, body: str) -> int:
        body = normalize(body)
        digest = hashlib.sha256(body.encode('utf-8')).hexdigest()
        if digest not in text_ids:
            text_ids[digest] = len(text_bodies) + 1
            text_bodies.append((title, body, []))
        return text_ids[digest]

    # Registered first so that a jar's verbatim copy of, say, the Apache
    # license is titled by the license's name, not by whichever jar came first.
    for spdx in sorted({library.library.license for library in libraries}):
        if LICENSES[spdx].canonical_text:
            register(LICENSES[spdx].name, license_file(LICENSES[spdx].canonical_text))

    library_text_ids: List[List[int]] = []
    for library in libraries:
        ids = []
        for title, body in library.texts:
            text_id = register(title, body)
            users = text_bodies[text_id - 1][2]
            if library.display_name not in users:
                users.append(library.display_name)
            if text_id not in ids:
                ids.append(text_id)
        library_text_ids.append(ids)

    rule = '=' * 79
    out = [
        'THIRD-PARTY SOFTWARE NOTICES FOR PERSES',
        rule,
        '',
        'Generated by scripts/generate_third_party_licenses.py. Do not edit by hand.',
        '',
        'Perses is licensed under the GNU General Public License, version 3 or',
        'later (see LICENSE). perses_deploy.jar also contains the third-party',
        'libraries below, each under its own license. Where a library is offered',
        'under a choice of licenses, the one listed is the license under which',
        'Perses uses it. The numbers refer to the texts in the second part.',
        '',
        '',
        'LIBRARIES',
        '-' * 79,
        '',
    ]
    for library, ids in zip(libraries, library_text_ids):
        out.append(f'{library.display_name} {library.version}')
        out.append(f'    License: {library.library.license}')
        if library.library.note:
            out.append(f'    Note:    {library.library.note}')
        if library.library.text_source:
            out.append(f'    Text:    copied from {library.library.text_source}')
        out.append('    Texts:   ' + ' '.join(f'[{i}]' for i in ids))
        out.append('')
    out += ['', 'LICENSE AND NOTICE TEXTS', '-' * 79, '']
    for index, (title, body, users) in enumerate(text_bodies, start=1):
        out.append(rule)
        out.append(f'[{index}] {title}')
        out.append('    Applies to: ' + ', '.join(users))
        out.append(rule)
        out.append('')
        out.append(body)
    return '\n'.join(out)

def generate() -> str:
    run(['bazelisk', 'build', DEPLOY_JAR_TARGET])
    libraries = resolve_libraries(query_imports(), bazel_info('output_base'))
    check_deploy_jar_is_covered(libraries)
    return render(libraries)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.split('\n\n')[0])
    parser.add_argument('--output', default=DEFAULT_OUTPUT,
                        help='Path relative to the repository root (default: %(default)s).')
    parser.add_argument('--check', action='store_true',
                        help='Do not write; exit 1 if the output file is out of date.')
    args = parser.parse_args()
    try:
        content = generate()
    except LicenseError as e:
        print(f'error: {e}', file=sys.stderr)
        return 1
    output = os.path.join(ROOT, args.output)
    if args.check:
        current = open(output, encoding='utf-8').read() if os.path.exists(output) else None
        if current != content:
            print(f'error: {args.output} is out of date. Run '
                  'scripts/generate_third_party_licenses.py and commit the result.',
                  file=sys.stderr)
            return 1
        print(f'{args.output} is up to date.')
        return 0
    with open(output, 'w', encoding='utf-8') as f:
        f.write(content)
    print(f'Wrote {args.output}.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
