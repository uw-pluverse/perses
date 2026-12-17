#!/usr/bin/env python3
"""Generates THIRD_PARTY_LICENSES for perses_deploy.jar.

The file lists the third-party libraries and ANTLR grammars in
//src/org/perses:perses_deploy.jar, and the code ported from other projects
(PORTED_CODE), with the license Perses uses each under,
followed by the license and notice texts those licenses require to ship with
the binary. The deploy jar cannot carry these texts by itself: when Bazel
merges jars it keeps only the first META-INF/LICENSE, META-INF/NOTICE,
LICENSE, ... it meets, so every other library's copy is silently dropped.

  scripts/generate_third_party_licenses.py           # rewrite THIRD_PARTY_LICENSES
  scripts/generate_third_party_licenses.py --check   # exit 1 if it is stale

release.py runs the check before tagging: the release jar embeds the committed
file, and the snap is packed from that jar.

What is bundled comes from `bazel query --noimplicit_deps` over
//src/org/perses:perses: every jvm_import (Maven), java_import (vendored jar)
and .g4 grammar the binary depends on. The query cannot see the two jars that
toolchains add, the protobuf runtime (added by java_proto_library) and
rules_kotlin's own kotlin-stdlib, so those are in TOOLCHAIN_LIBRARIES. Without
--noimplicit_deps the query would instead also return build-only tools that
never reach the jar. To catch whatever the query misses next, every class in
the built deploy jar must belong to Perses or to a library found here.

Licenses are detected rather than declared:
  - a Maven library's from its POM, following parent POMs, which are fetched
    from Maven Central when Bazel did not download them;
  - a grammar's from its leading comment, else from its lexer/parser
    partner's, else from a LICENSE file in its directory. Perses's own grammars
    carry Perses's copyright header;
  - a vendored or toolchain jar's from its license file.
MAVEN_OVERRIDES and GRAMMAR_OVERRIDES record what detection cannot decide: a
choice between licenses, metadata that is wrong, and code with no license.
Anything else detection cannot classify stops the script.
"""

import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
import urllib.error
import urllib.request
import xml.etree.ElementTree as ElementTree
import zipfile
from dataclasses import dataclass, field
from typing import Dict, Iterable, List, Optional, Set, Tuple

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LICENSE_TEXT_DIR = 'third_party/licenses'
MAVEN_TEXT_DIR = 'third_party/licenses/maven'
DEFAULT_OUTPUT = 'THIRD_PARTY_LICENSES'
BINARY_TARGET = '//src/org/perses:perses'
DEPLOY_JAR_TARGET = '//src/org/perses:perses_deploy.jar'
DEPLOY_JAR_PATH = 'bazel-bin/src/org/perses/perses_deploy.jar'
PROJECT_CLASS_PREFIX = 'org/perses/'
GRAMMAR_DIR = 'src/org/perses/grammar/'
PERSES_HEADER_MARKER = 'This file is part of Perses.'
MAVEN_CENTRAL = 'https://repo1.maven.org/maven2'


@dataclass(frozen=True)
class License:
    name: str
    # The license text, for licenses whose text is the same for every project.
    # None for licenses (BSD, MIT, ...) whose required text includes each
    # project's own copyright line, which must come from the project.
    canonical_text: Optional[str] = None
    # False only for NOASSERTION, where there is no text to ship.
    requires_text: bool = True


LICENSES: Dict[str, License] = {
    'Apache-2.0': License('Apache License 2.0', 'Apache-2.0.txt'),
    'BSD-2-Clause': License('BSD 2-Clause License'),
    'BSD-3-Clause': License('BSD 3-Clause License'),
    'EPL-2.0': License('Eclipse Public License 2.0', 'EPL-2.0.txt'),
    'GPL-2.0-with-classpath-exception': License(
        'GNU General Public License v2.0 with the Classpath Exception'),
    'GPL-3.0': License('GNU General Public License v3.0'),
    'LGPL-2.1-or-later': License(
        'GNU Lesser General Public License v2.1 or later', 'LGPL-2.1.txt'),
    'MIT': License('MIT License'),
    'NCSA': License('University of Illinois/NCSA Open Source License'),
    # The SPDX id for "the license could not be determined". Only an override
    # can assign it, and its note must say what was checked.
    'NOASSERTION': License('No license stated', requires_text=False),
    'Unicode-DFS-2016': License('Unicode License Agreement - Data Files and Software'),
}

# License names in POM files.
POM_LICENSE_PATTERNS: List[Tuple[str, str]] = [
    (r'apache', 'Apache-2.0'),
    (r'lesser general public license.*2\.1|lgpl-2\.1', 'LGPL-2.1-or-later'),
    (r'eclipse public license.*2\.0|^epl-2\.0$', 'EPL-2.0'),
    (r'general public license.*classpath exception', 'GPL-2.0-with-classpath-exception'),
    (r'\bmit\b', 'MIT'),
    (r'bsd 2|simplified bsd', 'BSD-2-Clause'),
    (r'bsd', 'BSD-3-Clause'),
    (r'unicode|icu', 'Unicode-DFS-2016'),
]

# Phrases in license texts and headers, matched after normalize_for_matching.
# Each is specific to its license's own text: the GPL-3.0 text, for one,
# mentions the LGPL by name, so a bare license name would misfire.
TEXT_LICENSE_PATTERNS: List[Tuple[str, str]] = [
    (r'apache license,? version 2\.0', 'Apache-2.0'),
    (r'permission is hereby granted, free of charge, to any person obtaining a copy', 'MIT'),
    (r'gnu general public license version 3, 29 june 2007', 'GPL-3.0'),
    (r'gnu lesser general public license version 2\.1, february 1999', 'LGPL-2.1-or-later'),
    (r'eclipse public license - v 2\.0', 'EPL-2.0'),
    (r'unicode, inc\. license agreement - data files and software', 'Unicode-DFS-2016'),
]
BSD_PATTERN = r'redistribution and use in source and binary forms'
# Only the 3-clause form restricts using the authors' names to endorse.
BSD_THIRD_CLAUSE_PATTERN = r'endorse or promote'


@dataclass(frozen=True)
class Override:
    license: str
    note: str
    # The license is not one of those detected, because the metadata is wrong.
    contradicts_detection: bool = False


MAVEN_OVERRIDES: Dict[str, Override] = {
    'net.java.dev.jna:jna': Override(
        'Apache-2.0',
        'Offered under LGPL-2.1-or-later or Apache-2.0; Perses uses it under '
        'Apache-2.0.'),
    'net.java.dev.jna:jna-platform': Override(
        'Apache-2.0', 'See net.java.dev.jna:jna.'),
    'org.checkerframework:checker-compat-qual': Override(
        'MIT',
        'Offered under GPL-2.0 with the Classpath Exception or MIT; Perses uses '
        'it under MIT, which the upstream LICENSE.txt applies to the annotation '
        '(qual) files this jar contains.'),
    'org.eclipse.lsp4j:org.eclipse.lsp4j': Override(
        'BSD-3-Clause',
        'Offered under EPL-2.0 or the Eclipse Distribution License 1.0 '
        '(BSD-3-Clause), per the SPDX headers of its sources; Perses uses it under '
        'the latter. The POM lists only EPL-2.0, and the about.html in the jar is '
        'a stale EPL-1.0 template.',
        contradicts_detection=True),
    'org.eclipse.lsp4j:org.eclipse.lsp4j.jsonrpc': Override(
        'BSD-3-Clause', 'See org.eclipse.lsp4j:org.eclipse.lsp4j.',
        contradicts_detection=True),
    'org.jgrapht:jgrapht-core': Override(
        'LGPL-2.1-or-later',
        'Offered under EPL-2.0 or LGPL-2.1-or-later; Perses uses it under '
        'LGPL-2.1-or-later.'),
}

_JAVA_20_GRAMMAR = Override(
    'NOASSERTION',
    'From https://github.com/antlr/grammars-v4/tree/master/java/java20, added by '
    'Ken Domino in 2023. Neither the grammar files, their grammars-v4 directory, '
    'nor the grammars-v4 repository state a license.')

# Keyed by path relative to GRAMMAR_DIR.
GRAMMAR_OVERRIDES: Dict[str, Override] = {
    'java/Java20Lexer.g4': _JAVA_20_GRAMMAR,
    'java/Java20Parser.g4': _JAVA_20_GRAMMAR,
}


@dataclass(frozen=True)
class VendoredLibrary:
    name: str
    version: str
    license_file: str


# Keyed by the java_import label.
VENDORED_LIBRARIES: Dict[str, VendoredLibrary] = {
    '//third_party/memory_measurer:object_explorer': VendoredLibrary(
        'object-explorer (memory-measurer)', 'unversioned',
        'third_party/memory_measurer/LICENSE.txt'),
}


@dataclass(frozen=True)
class PortedCode:
    name: str
    license: str
    # Where the ported code is, and what it was ported from.
    note: str
    license_file: str


# Code in Perses's own sources that is a translation of another project's code.
# No query can find it: it has no jar and no file type of its own, so each
# entry is declared here, next to the license file its port keeps in the tree.
PORTED_CODE: List[PortedCode] = [
    PortedCode(
        'C-Reduce (clang_delta)', 'NCSA',
        'The C/C++ transformations in astra/cxx that are translations of '
        'clang_delta passes, from https://github.com/csmith-project/creduce.',
        'astra/cxx/LICENSE-CREDUCE'),
]


@dataclass(frozen=True)
class ToolchainLibrary:
    name: str
    # Matched against the directory names under <output_base>/external.
    repository_pattern: str
    # The classes it puts in the deploy jar; at least one must be present, so
    # an entry that stops applying is noticed.
    class_prefix: str
    # Files in the repository: the first decides the license, all are shipped.
    license_files: Tuple[str, ...]
    # A jar in the repository whose manifest gives the version; without it the
    # version is read from the repository's MODULE.bazel.
    versioned_jar: Optional[str] = None
    # Bazel targets that wrap its jars. The query reports them when a target
    # depends on one directly; they are covered by this entry.
    target_prefix: Optional[str] = None


TOOLCHAIN_LIBRARIES: List[ToolchainLibrary] = [
    ToolchainLibrary(
        'Protocol Buffers (protobuf-java)', r'^protobuf\+$',
        class_prefix='com/google/protobuf/',
        license_files=('LICENSE',)),
    # MODULE.bazel overrides Maven's kotlin-stdlib and kotlin-reflect with these
    # toolchain jars, so they are the only Kotlin runtime in the deploy jar.
    ToolchainLibrary(
        'Kotlin standard library and kotlin-reflect (bundled with rules_kotlin)',
        r'^rules_kotlin\+\+.*com_github_jetbrains_kotlin_git$',
        class_prefix='kotlin/',
        license_files=('license/LICENSE.txt', 'license/NOTICE.txt'),
        versioned_jar='lib/kotlin-stdlib.jar',
        target_prefix='@io_bazel_rules_kotlin//kotlin/compiler:'),
]

# Matches LICENSE, NOTICE, COPYING and variants such as META-INF/LICENSE.txt or
# META-INF/FastDoubleParser-NOTICE. HTML is skipped: Eclipse jars carry an
# about.html template that does not reliably state the license (lsp4j's says
# EPL-1.0).
NOTICE_ENTRY_PATTERN = re.compile(
    r'(?i)(?:^|/)(?:[^/]*[-_.])?(?:license|licence|notice|copying)(?:[-_.][^/]*)?$')
LICENSE_FILE_PATTERN = re.compile(r'(?i)^(?:license|licence|copying)(?:[-_.].*)?$')


class LicenseError(Exception):
    pass


@dataclass
class ResolvedLibrary:
    display_name: str
    version: str
    license: str
    # (title, text) pairs.
    texts: List[Tuple[str, str]]
    notes: List[str] = field(default_factory=list)
    jar_path: Optional[str] = None
    class_prefix: Optional[str] = None
    files: Tuple[str, ...] = ()


def run(command: List[str]) -> str:
    return subprocess.run(command, cwd=ROOT, check=True, text=True,
                          stdout=subprocess.PIPE).stdout


def read_text(data: bytes) -> str:
    return data.decode('utf-8', errors='replace').replace('\r\n', '\n')


def read_file(path: str) -> str:
    with open(path, encoding='utf-8', errors='replace') as f:
        return f.read().replace('\r\n', '\n')


def normalize_for_matching(text: str) -> str:
    text = re.sub(r'[*/#]', ' ', text.lower())
    return re.sub(r'\s+', ' ', text)


def detect_licenses_in_text(text: str) -> Set[str]:
    normalized = normalize_for_matching(text)
    found = {spdx for pattern, spdx in TEXT_LICENSE_PATTERNS
             if re.search(pattern, normalized)}
    if re.search(BSD_PATTERN, normalized):
        found.add('BSD-3-Clause' if re.search(BSD_THIRD_CLAUSE_PATTERN, normalized)
                  else 'BSD-2-Clause')
    return found


def spdx_of_pom_license(name: str) -> Optional[str]:
    for pattern, spdx in POM_LICENSE_PATTERNS:
        if re.search(pattern, name, re.IGNORECASE):
            return spdx
    return None


def decide_license(subject: str, detected: Set[str], override: Optional[Override]) -> str:
    if override:
        if override.license not in LICENSES:
            raise LicenseError(f'{subject}: unknown license {override.license}.')
        if detected and override.license not in detected and not override.contradicts_detection:
            raise LicenseError(
                f'{subject}: the override says {override.license}, but detection now '
                f'finds {sorted(detected)}. The license may have changed with an '
                'upgrade: check it and fix the override.')
        return override.license
    if not detected:
        raise LicenseError(
            f'{subject}: no license could be detected. Find out its license, then '
            'add its license file or an override.')
    if len(detected) > 1:
        raise LicenseError(
            f'{subject}: offered under {sorted(detected)}. Add an override choosing '
            'the one Perses uses it under.')
    return next(iter(detected))


def canonical_text(license: str) -> List[Tuple[str, str]]:
    canonical = LICENSES[license].canonical_text
    if not canonical:
        return []
    return [(LICENSES[license].name, read_file(os.path.join(ROOT, LICENSE_TEXT_DIR, canonical)))]


def notice_texts_in_jar(jar_path: str, label: str) -> List[Tuple[str, str]]:
    texts = []
    with zipfile.ZipFile(jar_path) as jar:
        for entry in sorted(jar.namelist()):
            if entry.endswith('/') or entry.endswith('.class') or entry.endswith('.html'):
                continue
            if NOTICE_ENTRY_PATTERN.search(entry):
                texts.append((f'{entry} from {label}', read_text(jar.read(entry))))
    return texts


def check_texts(libraries: Iterable[ResolvedLibrary]) -> None:
    for library in libraries:
        if LICENSES[library.license].requires_text and not library.texts:
            raise LicenseError(
                f'{library.display_name}: {library.license} requires shipping its '
                'text with the copyright line, but none was found. Add the '
                'project\'s LICENSE file (see third_party/licenses/README.md).')


# ---------------------------------------------------------------------------
# Libraries
# ---------------------------------------------------------------------------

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


def pom_cache_dir() -> str:
    base = os.environ.get('XDG_CACHE_HOME') or os.path.expanduser('~/.cache')
    return os.path.join(base, 'perses', 'third-party-license-poms')


def pom_relative_path(group: str, artifact: str, version: str) -> str:
    return f'{group.replace(".", "/")}/{artifact}/{version}/{artifact}-{version}.pom'


def locate_pom(group: str, artifact: str, version: str, maven2_root: str) -> str:
    relative = pom_relative_path(group, artifact, version)
    local = os.path.join(maven2_root, relative)
    if os.path.exists(local):
        return local
    cached = os.path.join(pom_cache_dir(), relative)
    if not os.path.exists(cached):
        url = f'{MAVEN_CENTRAL}/{relative}'
        try:
            with urllib.request.urlopen(url, timeout=30) as response:
                data = response.read()
        except (urllib.error.URLError, OSError) as e:
            raise LicenseError(f'Cannot fetch the parent POM {url}: {e}') from e
        os.makedirs(os.path.dirname(cached), exist_ok=True)
        with open(cached, 'wb') as f:
            f.write(data)
    return cached


def pom_license_names(pom_path: str, maven2_root: str) -> List[str]:
    """Returns the license names a POM declares, inheriting from its parents."""
    for _ in range(10):
        root = ElementTree.parse(pom_path).getroot()
        namespace = root.tag[:root.tag.index('}') + 1] if root.tag.startswith('{') else ''
        names = [name.text.strip()
                 for name in root.findall(
                     f'{namespace}licenses/{namespace}license/{namespace}name')
                 if name.text]
        if names:
            return names
        parent = root.find(f'{namespace}parent')
        if parent is None:
            return []
        coordinates = [parent.findtext(f'{namespace}{tag}', '').strip()
                       for tag in ('groupId', 'artifactId', 'version')]
        if not all(coordinates) or any('${' in c for c in coordinates):
            raise LicenseError(f'{pom_path}: cannot read its parent coordinates.')
        pom_path = locate_pom(*coordinates, maven2_root)
    raise LicenseError(f'{pom_path}: the parent POM chain is too deep.')


def detect_pom_licenses(coordinates: str, pom_path: str, maven2_root: str) -> Set[str]:
    detected = set()
    for name in pom_license_names(pom_path, maven2_root):
        spdx = spdx_of_pom_license(name)
        if spdx is None:
            raise LicenseError(
                f'{coordinates}: the POM declares a license named {name!r} that '
                'POM_LICENSE_PATTERNS does not recognize. Look it up and add a pattern.')
        detected.add(spdx)
    return detected


def resolve_maven(rule: dict) -> ResolvedLibrary:
    group, artifact, version = attribute(rule, 'maven_coordinates').split(':')[:3]
    coordinates = f'{group}:{artifact}'
    jar_path = os.path.join(package_dir(rule), attribute(rule, 'jar').split(':', 1)[1])
    marker = '/maven2/'
    if marker not in jar_path:
        raise LicenseError(f'{coordinates}: {jar_path} is not in a Maven repository layout.')
    maven2_root = jar_path[:jar_path.index(marker) + len(marker)]
    override = MAVEN_OVERRIDES.get(coordinates)
    detected = detect_pom_licenses(
        coordinates, os.path.splitext(jar_path)[0] + '.pom', maven2_root)
    license = decide_license(coordinates, detected, override)
    label = f'{coordinates}:{version}'
    texts = notice_texts_in_jar(jar_path, label)
    project_text = os.path.join(ROOT, MAVEN_TEXT_DIR, group, f'{artifact}.txt')
    if os.path.exists(project_text):
        texts.append((f'LICENSE of {coordinates}', read_file(project_text)))
    texts += canonical_text(license)
    notes = [override.note] if override else []
    return ResolvedLibrary(coordinates, version, license, texts, notes, jar_path=jar_path)


def resolve_from_license_files(name: str, version: str, license_files: List[str],
                               jar_path: Optional[str] = None,
                               class_prefix: Optional[str] = None) -> ResolvedLibrary:
    texts = [(f'{os.path.basename(path)} for {name}', read_file(path))
             for path in license_files]
    license = decide_license(name, detect_licenses_in_text(texts[0][1]), None)
    if jar_path:
        texts += notice_texts_in_jar(jar_path, name)
    texts += canonical_text(license)
    return ResolvedLibrary(name, version, license, texts, jar_path=jar_path,
                           class_prefix=class_prefix)


def resolve_vendored(rule: dict, vendored: VendoredLibrary) -> ResolvedLibrary:
    jars = attribute(rule, 'jars') or []
    if len(jars) != 1:
        raise LicenseError(f'{rule["name"]}: expected exactly one jar, found {jars}.')
    jar_path = os.path.join(package_dir(rule), jars[0].split(':', 1)[1])
    return resolve_from_license_files(
        vendored.name, vendored.version, [os.path.join(ROOT, vendored.license_file)],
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
        match = re.search(r'\bversion\s*=\s*"([^"]+)"', read_file(module_file))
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
    if entry.versioned_jar:
        version = jar_version(os.path.join(repository, entry.versioned_jar))
    else:
        version = repository_version(repository)
    return resolve_from_license_files(
        entry.name, version, [os.path.join(repository, f) for f in entry.license_files],
        class_prefix=entry.class_prefix)


def is_project_label(label: str) -> bool:
    return label.startswith('//') and not label.startswith('//third_party/')


def resolve_libraries(rules: List[dict], output_base: str) -> List[ResolvedLibrary]:
    resolved: Dict[Tuple[str, str], ResolvedLibrary] = {}
    seen_coordinates = set()
    for rule in rules:
        label = rule['name']
        if attribute(rule, 'maven_coordinates'):
            library = resolve_maven(rule)
            seen_coordinates.add(library.display_name)
        elif label in VENDORED_LIBRARIES:
            library = resolve_vendored(rule, VENDORED_LIBRARIES[label])
        elif is_project_label(label) or any(
                t.target_prefix and label.startswith(t.target_prefix)
                for t in TOOLCHAIN_LIBRARIES):
            continue
        else:
            raise LicenseError(
                f'{label} is bundled in the deploy jar but has no entry in '
                'VENDORED_LIBRARIES. Add one pointing at its license file.')
        resolved.setdefault((library.display_name, library.version), library)
    stale = sorted(set(MAVEN_OVERRIDES) - seen_coordinates)
    if stale:
        raise LicenseError(f'MAVEN_OVERRIDES has {stale[0]}, which is no longer bundled. '
                           'Remove it.')
    for entry in TOOLCHAIN_LIBRARIES:
        library = resolve_toolchain(entry, output_base)
        resolved.setdefault((library.display_name, library.version), library)
    check_texts(resolved.values())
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
    # A multi-release jar keeps per-Java-version copies of a class under
    # META-INF/versions/<n>/; they belong to whatever owns the class itself.
    missing = sorted(c for c in classes
                     if c not in known
                     and not re.sub(r'^META-INF/versions/\d+/', '', c).startswith(tuple(prefixes)))
    if missing:
        sample = '\n  '.join(missing[:10])
        raise LicenseError(
            f'{len(missing)} classes in {DEPLOY_JAR_PATH} belong to no known library, so '
            f'their license is unknown. bazel query did not report the jar they come '
            f'from; find it and add it to TOOLCHAIN_LIBRARIES:\n  {sample}')


# ---------------------------------------------------------------------------
# Grammars
# ---------------------------------------------------------------------------

def query_grammars() -> List[str]:
    output = run(['bazelisk', 'query', '--noimplicit_deps',
                  f'filter("\\.g4$", kind("source file", deps({BINARY_TARGET})))'])
    paths = []
    for label in output.split():
        package, name = label[2:].split(':', 1)
        path = f'{package}/{name}'
        if not path.startswith(GRAMMAR_DIR):
            raise LicenseError(f'{label} is a grammar outside {GRAMMAR_DIR}; '
                               'extend the script to cover it.')
        paths.append(path[len(GRAMMAR_DIR):])
    return sorted(paths)


def grammar_header(path: str) -> Optional[str]:
    """Returns the leading comment of a grammar if it states a copyright or license."""
    full_path = os.path.join(ROOT, GRAMMAR_DIR, path)
    if not os.path.exists(full_path):
        return None
    content = read_file(full_path).lstrip()
    if not content.startswith('/*') or '*/' not in content:
        return None
    header = content[:content.index('*/') + 2]
    return header if re.search(r'(?i)copyright|licen[cs]e', header) else None


def partner_grammars(path: str) -> List[str]:
    """Returns the other half of a lexer/parser pair, which shares its license."""
    directory, name = os.path.split(path)
    stem = name[:-len('.g4')]
    if stem.endswith('Lexer'):
        base = stem[:-len('Lexer')]
        candidates = [f'{base}Parser.g4', f'{base}.g4']
    elif stem.endswith('Parser'):
        candidates = [f'{stem[:-len("Parser")]}Lexer.g4']
    else:
        candidates = [f'{stem}Lexer.g4', f'{stem}Parser.g4']
    return [os.path.join(directory, c) for c in candidates]


def license_files_near(path: str) -> List[str]:
    """Returns the license files in the grammar's directory or its parents, up to
    the grammar's language directory."""
    directory = os.path.dirname(path)
    while directory:
        full_dir = os.path.join(ROOT, GRAMMAR_DIR, directory)
        found = sorted(os.path.join(GRAMMAR_DIR, directory, name)
                       for name in os.listdir(full_dir)
                       if LICENSE_FILE_PATTERN.match(name)
                       and os.path.isfile(os.path.join(full_dir, name)))
        if found:
            return found
        directory = os.path.dirname(directory)
    return []


def grammar_notice(path: str) -> Tuple[List[Tuple[str, str]], List[str], bool]:
    """Returns (texts, notes, is_perses_own) for one grammar file."""
    header = grammar_header(path)
    if header and PERSES_HEADER_MARKER in header:
        return [], [], True
    if header:
        return [(f'Header of {path}', header)], [], False
    for partner in partner_grammars(path):
        partner_header = grammar_header(partner)
        if partner_header and PERSES_HEADER_MARKER not in partner_header:
            note = (f'{os.path.basename(path)} has no header of its own; the header '
                    f'of {os.path.basename(partner)} covers it.')
            return [(f'Header of {partner}', partner_header)], [note], False
    texts = [(f'{os.path.relpath(f, GRAMMAR_DIR)}', read_file(os.path.join(ROOT, f)))
             for f in license_files_near(path)]
    return texts, [], False


def grammar_group_dir(path: str) -> str:
    directory = os.path.dirname(path)
    return directory[:-len('/preprocessed')] if directory.endswith('/preprocessed') else directory


def resolve_grammars(paths: List[str]) -> List[ResolvedLibrary]:
    stale = sorted(set(GRAMMAR_OVERRIDES) - set(paths))
    if stale:
        raise LicenseError(f'GRAMMAR_OVERRIDES has {stale[0]}, which no longer goes into '
                           'the deploy jar. Remove it.')
    groups: Dict[Tuple[str, str], ResolvedLibrary] = {}
    for path in paths:
        texts, notes, is_perses_own = grammar_notice(path)
        if is_perses_own:
            continue
        override = GRAMMAR_OVERRIDES.get(path)
        detected: Set[str] = set()
        for _, text in texts:
            detected |= detect_licenses_in_text(text)
        license = decide_license(GRAMMAR_DIR + path, detected, override)
        if override:
            notes = notes + [override.note]
        key = (grammar_group_dir(path), license)
        group = groups.setdefault(key, ResolvedLibrary(key[0], '', license, []))
        group.files += (path,)
        group.texts += [t for t in texts if t not in group.texts]
        group.notes += [n for n in notes if n not in group.notes]
    for group in groups.values():
        group.texts += canonical_text(group.license)
    dirs = [directory for directory, _ in groups]
    for (directory, _), group in groups.items():
        group.display_name = f'{directory} grammar'
        if dirs.count(directory) > 1:
            names = ', '.join(os.path.basename(f) for f in group.files)
            group.display_name += f' ({names})'
    check_texts(groups.values())
    return sorted(groups.values(), key=lambda g: g.display_name.lower())


# ---------------------------------------------------------------------------
# Output
# ---------------------------------------------------------------------------

def normalize(text: str) -> str:
    lines = [line.rstrip() for line in text.replace('\r\n', '\n').split('\n')]
    return '\n'.join(lines).strip('\n') + '\n'


def resolve_ported_code() -> List[ResolvedLibrary]:
    return [
        ResolvedLibrary(
            display_name=entry.name, version='', license=entry.license,
            texts=[(entry.license_file, read_file(os.path.join(ROOT, entry.license_file)))],
            notes=[entry.note])
        for entry in PORTED_CODE
    ]


def render(libraries: List[ResolvedLibrary], grammars: List[ResolvedLibrary],
           ported_code: List[ResolvedLibrary]) -> str:
    text_ids: Dict[str, int] = {}
    text_bodies: List[Tuple[str, str, List[str]]] = []

    def register(title: str, body: str) -> int:
        body = normalize(body)
        digest = hashlib.sha256(body.encode('utf-8')).hexdigest()
        if digest not in text_ids:
            text_ids[digest] = len(text_bodies) + 1
            text_bodies.append((title, body, []))
        return text_ids[digest]

    everything = libraries + grammars + ported_code
    # Registered first so that a jar's verbatim copy of, say, the Apache
    # license is titled by the license's name, not by whichever jar came first.
    for spdx in sorted({library.license for library in everything}):
        for title, body in canonical_text(spdx):
            register(title, body)

    text_ids_of: Dict[int, List[int]] = {}
    for library in everything:
        ids = []
        for title, body in library.texts:
            text_id = register(title, body)
            users = text_bodies[text_id - 1][2]
            if library.display_name not in users:
                users.append(library.display_name)
            if text_id not in ids:
                ids.append(text_id)
        text_ids_of[id(library)] = ids

    def describe(library: ResolvedLibrary) -> List[str]:
        lines = [f'{library.display_name} {library.version}'.rstrip(),
                 f'    License: {library.license}']
        if library.files:
            lines.append('    Files:   ' + ', '.join(library.files))
        for note in library.notes:
            lines.append(f'    Note:    {note}')
        ids = text_ids_of[id(library)]
        lines.append('    Texts:   ' + (' '.join(f'[{i}]' for i in ids) or '(none)'))
        lines.append('')
        return lines

    rule = '=' * 79
    out = [
        'THIRD-PARTY SOFTWARE NOTICES FOR PERSES',
        rule,
        '',
        'Generated by scripts/generate_third_party_licenses.py. Do not edit by hand.',
        '',
        'Perses is licensed under the GNU General Public License, version 3 or',
        'later (see LICENSE). perses_deploy.jar also contains the third-party',
        'libraries and grammars below, and code ported from other projects,',
        'each under its own license. For each grammar the jar holds the',
        'grammar files and the parser that ANTLR generates from them; grammar',
        f'paths are relative to {GRAMMAR_DIR}. Where something is',
        'offered under a choice of licenses, the one listed is the license',
        'under which Perses uses it. The numbers refer to the texts in the',
        'last part.',
        '',
        '',
        'LIBRARIES',
        '-' * 79,
        '',
    ]
    for library in libraries:
        out += describe(library)
    out += ['', 'GRAMMARS', '-' * 79, '']
    for grammar in grammars:
        out += describe(grammar)
    out += ['', 'PORTED CODE', '-' * 79, '']
    for ported in ported_code:
        out += describe(ported)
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
    return render(libraries, resolve_grammars(query_grammars()), resolve_ported_code())


def is_up_to_date(output: str = DEFAULT_OUTPUT) -> bool:
    path = os.path.join(ROOT, output)
    return os.path.exists(path) and read_file(path) == generate()


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.split('\n\n')[0])
    parser.add_argument('--output', default=DEFAULT_OUTPUT,
                        help='Path relative to the repository root (default: %(default)s).')
    parser.add_argument('--check', action='store_true',
                        help='Do not write; exit 1 if the output file is out of date.')
    args = parser.parse_args()
    try:
        if args.check:
            if not is_up_to_date(args.output):
                print(f'error: {args.output} is out of date. Run '
                      'scripts/generate_third_party_licenses.py and commit the result.',
                      file=sys.stderr)
                return 1
            print(f'{args.output} is up to date.')
            return 0
        content = generate()
    except LicenseError as e:
        print(f'error: {e}', file=sys.stderr)
        return 1
    with open(os.path.join(ROOT, args.output), 'w', encoding='utf-8') as f:
        f.write(content)
    print(f'Wrote {args.output}.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
