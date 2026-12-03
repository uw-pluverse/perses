#!/usr/bin/env python3

import os
import shutil
import tempfile
import unittest

import generate_third_party_licenses as licenses

MIT_HEADER = '''/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014 by Bart Kiers
 *
 * Permission is hereby granted, free of charge, to any person
 * obtaining a copy of this software and associated documentation
 * files (the "Software"), to deal in the Software without restriction.
 */'''

BSD_3_HEADER = '''/*
 [The "BSD licence"]
 Copyright (c) 2013 Sam Harwell
 Redistribution and use in source and binary forms, with or without
 modification, are permitted provided that the following conditions are met:
 3. The name of the author may not be used to endorse or promote products
    derived from this software without specific prior written permission.
*/'''

BSD_2_TEXT = '''Copyright (c) 2015, Atlassian Pty Ltd
Redistribution and use in source and binary forms, with or without
modification, are permitted provided that the following conditions are met:
* Redistributions of source code must retain the above copyright notice.'''

APACHE_HEADER = '''/*
 * Copyright 2018 The GraphicsFuzz Project Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 */'''

# The GPL-3.0 text names the LGPL; that must not read as an LGPL license.
GPL_3_TEXT = '''                    GNU GENERAL PUBLIC LICENSE
                       Version 3, 29 June 2007
consider it more useful to permit linking proprietary applications with
the library.  If this is what you want to do, use the GNU Lesser General
Public License instead of this License.'''


class DetectLicensesInTextTest(unittest.TestCase):

    def test_mit_header(self):
        self.assertEqual(licenses.detect_licenses_in_text(MIT_HEADER), {'MIT'})

    def test_bsd_variants_are_told_apart_by_the_endorsement_clause(self):
        self.assertEqual(licenses.detect_licenses_in_text(BSD_3_HEADER), {'BSD-3-Clause'})
        self.assertEqual(licenses.detect_licenses_in_text(BSD_2_TEXT), {'BSD-2-Clause'})

    def test_apache_header(self):
        self.assertEqual(licenses.detect_licenses_in_text(APACHE_HEADER), {'Apache-2.0'})

    def test_gpl_3_text_is_not_mistaken_for_the_lgpl_it_mentions(self):
        self.assertEqual(licenses.detect_licenses_in_text(GPL_3_TEXT), {'GPL-3.0'})

    def test_text_without_a_license(self):
        self.assertEqual(licenses.detect_licenses_in_text('lexer grammar Foo;'), set())


class DecideLicenseTest(unittest.TestCase):

    def test_single_detected_license_is_used(self):
        self.assertEqual(licenses.decide_license('x', {'MIT'}, None), 'MIT')

    def test_nothing_detected_without_override_fails(self):
        with self.assertRaises(licenses.LicenseError):
            licenses.decide_license('x', set(), None)

    def test_choice_of_licenses_needs_an_override(self):
        with self.assertRaises(licenses.LicenseError):
            licenses.decide_license('x', {'MIT', 'GPL-2.0-with-classpath-exception'}, None)
        choice = licenses.Override('MIT', 'Perses uses MIT.')
        self.assertEqual(
            licenses.decide_license('x', {'MIT', 'GPL-2.0-with-classpath-exception'}, choice),
            'MIT')

    def test_override_that_detection_no_longer_supports_fails(self):
        with self.assertRaises(licenses.LicenseError):
            licenses.decide_license('x', {'Apache-2.0'}, licenses.Override('MIT', 'note'))

    def test_override_marked_as_contradicting_detection_is_used(self):
        override = licenses.Override('BSD-3-Clause', 'POM is wrong.', contradicts_detection=True)
        self.assertEqual(licenses.decide_license('x', {'EPL-2.0'}, override), 'BSD-3-Clause')

    def test_override_applies_when_nothing_is_detected(self):
        override = licenses.Override('NOASSERTION', 'No license stated.')
        self.assertEqual(licenses.decide_license('x', set(), override), 'NOASSERTION')


class PartnerGrammarsTest(unittest.TestCase):

    def test_lexer_pairs_with_parser_or_combined_grammar(self):
        self.assertEqual(licenses.partner_grammars('cpp/CPP14Lexer.g4'),
                         ['cpp/CPP14Parser.g4', 'cpp/CPP14.g4'])

    def test_parser_pairs_with_lexer(self):
        self.assertEqual(licenses.partner_grammars('sql/mysql/MySqlParser.g4'),
                         ['sql/mysql/MySqlLexer.g4'])

    def test_combined_grammar_pairs_with_either_half(self):
        self.assertEqual(licenses.partner_grammars('solidity/Solidity.g4'),
                         ['solidity/SolidityLexer.g4', 'solidity/SolidityParser.g4'])


class PomLicenseNamesTest(unittest.TestCase):

    def setUp(self):
        self.maven2_root = tempfile.mkdtemp()

    def tearDown(self):
        shutil.rmtree(self.maven2_root)

    def write_pom(self, group, artifact, version, body):
        path = os.path.join(self.maven2_root,
                            licenses.pom_relative_path(group, artifact, version))
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'w') as f:
            f.write('<project xmlns="http://maven.apache.org/POM/4.0.0">'
                    f'{body}</project>')
        return path

    def test_licenses_declared_in_the_pom(self):
        pom = self.write_pom('org.example', 'lib', '1.0',
                             '<licenses><license><name>The MIT License</name></license>'
                             '</licenses>')
        self.assertEqual(licenses.pom_license_names(pom, self.maven2_root),
                         ['The MIT License'])

    def test_licenses_inherited_from_the_parent(self):
        self.write_pom('org.example', 'parent', '7',
                       '<licenses><license><name>Apache License, Version 2.0</name>'
                       '</license></licenses>')
        child = self.write_pom('org.example', 'lib', '1.0',
                               '<parent><groupId>org.example</groupId>'
                               '<artifactId>parent</artifactId><version>7</version></parent>')
        self.assertEqual(licenses.pom_license_names(child, self.maven2_root),
                         ['Apache License, Version 2.0'])

    def test_pom_without_licenses_or_parent(self):
        pom = self.write_pom('org.example', 'lib', '1.0', '')
        self.assertEqual(licenses.pom_license_names(pom, self.maven2_root), [])


if __name__ == '__main__':
    unittest.main()
