/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation. All rights reserved.
 *
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License v. 2.0, which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 *
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the
 * Eclipse Public License v. 2.0 are satisfied: GNU General Public License,
 * version 2 with the GNU Classpath Exception, which is available at
 * https://www.gnu.org/software/classpath/license.html.
 *
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 */

package org.eclipse.parsson.jsonpath.regex;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The regular expression cases of the JSONPath Compliance Test Suite, run directly against {@link IRegexp}.
 *
 * <p>Derived from {@code cts.json} of https://github.com/jsonpath-standard/jsonpath-compliance-test-suite at
 * commit 9c3681e0822c4ac3c806c5c9b07c3737bc7d82be (BSD-2-Clause): every test whose selector calls
 * {@code match()} or {@code search()} with a pattern (a string literal, or one read from the document), and
 * for each string the filter applies the function to, whether the test selects it (inverted for
 * {@code !match()} and {@code !search()}). Duplicates are left out, and so are the tests that never reach the
 * regex engine: invalid selectors and non-string arguments. The full selectors run in the TCK.
 */
class IRegexpComplianceTest {

    private static final Object[][] CASES = {
        {"functions, match, found match", "match", "a.*", "ab", true},
        {"functions, match, regex from the document", "match", "b.?b", "abc", false},
        {"functions, match, regex from the document", "match", "b.?b", "bcd", false},
        {"functions, match, regex from the document", "match", "b.?b", "bab", true},
        {"functions, match, regex from the document", "match", "b.?b", "bba", false},
        {"functions, match, regex from the document", "match", "b.?b", "bbab", false},
        {"functions, match, regex from the document", "match", "b.?b", "b", false},
        {"functions, match, not a match", "match", "a.*", "bc", false},
        {"functions, match, filter, match function, unicode char class, uppercase", "match", "\\p{Lu}", "\u0436", false},
        {"functions, match, filter, match function, unicode char class, uppercase", "match", "\\p{Lu}", "\u0416", true},
        {"functions, match, filter, match function, unicode char class, uppercase", "match", "\\p{Lu}", "1", false},
        {"functions, match, filter, match function, unicode char class, uppercase", "match", "\\p{Lu}", "\u0436\u0416", false},
        {"functions, match, filter, match function, unicode char class negated, uppercase", "match", "\\P{Lu}", "\u0436", true},
        {"functions, match, filter, match function, unicode char class negated, uppercase", "match", "\\P{Lu}", "\u0416", false},
        {"functions, match, filter, match function, unicode char class negated, uppercase", "match", "\\P{Lu}", "1", true},
        {"functions, match, filter, match function, unicode, surrogate pair", "match", "a.b", "a\uD800\uDD01b", true},
        {"functions, match, filter, match function, unicode, surrogate pair", "match", "a.b", "ab", false},
        {"functions, match, filter, match function, unicode, surrogate pair", "match", "a.b", "1", false},
        {"functions, match, dot matcher on \\u2028", "match", ".", "\u2028", true},
        {"functions, match, dot matcher on \\u2028", "match", ".", "\r", false},
        {"functions, match, dot matcher on \\u2028", "match", ".", "\n", false},
        {"functions, match, dot matcher on \\u2029", "match", ".", "\u2029", true},
        {"functions, match, arg is a function expression", "match", "a.*", "ba", false},
        {"functions, match, dot in character class", "match", "a[.b]c", "abc", true},
        {"functions, match, dot in character class", "match", "a[.b]c", "a.c", true},
        {"functions, match, dot in character class", "match", "a[.b]c", "axc", false},
        {"functions, match, escaped dot", "match", "a\\.c", "abc", false},
        {"functions, match, escaped dot", "match", "a\\.c", "a.c", true},
        {"functions, match, escaped dot", "match", "a\\.c", "axc", false},
        {"functions, match, escaped backslash before dot", "match", "a\\\\.c", "abc", false},
        {"functions, match, escaped backslash before dot", "match", "a\\\\.c", "a.c", false},
        {"functions, match, escaped backslash before dot", "match", "a\\\\.c", "axc", false},
        {"functions, match, escaped backslash before dot", "match", "a\\\\.c", "a\\\u2028c", true},
        {"functions, match, escaped left square bracket", "match", "a\\[.c", "abc", false},
        {"functions, match, escaped left square bracket", "match", "a\\[.c", "a.c", false},
        {"functions, match, escaped left square bracket", "match", "a\\[.c", "a[\u2028c", true},
        {"functions, match, escaped right square bracket", "match", "a[\\].]c", "abc", false},
        {"functions, match, escaped right square bracket", "match", "a[\\].]c", "a.c", true},
        {"functions, match, escaped right square bracket", "match", "a[\\].]c", "a\u2028c", false},
        {"functions, match, escaped right square bracket", "match", "a[\\].]c", "a]c", true},
        {"functions, match, anchored at the start", "match", "bc", "abc", false},
        {"functions, match, anchored at the start", "match", "bc", "bc", true},
        {"functions, match, anchored at the end", "match", "ab", "abc", false},
        {"functions, match, anchored at the end", "match", "ab", "ab", true},
        {"functions, match, not matched before a trailing newline", "match", "ab", "ab\n", false},
        {"functions, match, alternation", "match", "ab|cd", "ab", true},
        {"functions, match, alternation", "match", "ab|cd", "cd", true},
        {"functions, match, alternation", "match", "ab|cd", "ac", false},
        {"functions, match, alternation", "match", "ab|cd", "abcd", false},
        {"functions, match, alternation, anchored at the start", "match", "ab|cd", "xcd", false},
        {"functions, match, alternation, anchored at the end", "match", "ab|cd", "abx", false},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "\n", true},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "\r", true},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "\t", true},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "-", true},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "^", true},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "n", false},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "r", false},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "t", false},
        {"functions, match, single-char escapes in character class", "match", "[\\n\\r\\t\\-\\^]", "\\", false},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "abc", false},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "axc", false},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "ab", false},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "xab", false},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "^abc", true},
        {"functions, match, caret is an ordinary character", "match", "^ab.*", "^ab", true},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "abc", false},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "axc", false},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "ab", false},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "abcx", false},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "abc$", true},
        {"functions, match, dollar is an ordinary character", "match", ".*bc$", "xbc$", true},
        {"functions, match, caret in the middle", "match", "a^b", "a^b", true},
        {"functions, match, caret in the middle", "match", "a^b", "ab", false},
        {"functions, match, caret in the middle", "match", "a^b", "b", false},
        {"functions, match, dollar in the middle", "match", "a$b", "a$b", true},
        {"functions, match, dollar in the middle", "match", "a$b", "ab", false},
        {"functions, match, dollar in the middle", "match", "a$b", "a", false},
        {"functions, search, at the end", "search", "a.*", "the end is ab", true},
        {"functions, search, at the start", "search", "a.*", "ab is at the start", true},
        {"functions, search, in the middle", "search", "a.*", "contains two matches", true},
        {"functions, search, regex from the document", "search", "b.?b", "abc", false},
        {"functions, search, regex from the document", "search", "b.?b", "bcd", false},
        {"functions, search, regex from the document", "search", "b.?b", "bab", true},
        {"functions, search, regex from the document", "search", "b.?b", "bba", true},
        {"functions, search, regex from the document", "search", "b.?b", "bbab", true},
        {"functions, search, regex from the document", "search", "b.?b", "b", false},
        {"functions, search, not a match", "search", "a.*", "bc", false},
        {"functions, search, filter, search function, unicode char class, uppercase", "search", "\\p{Lu}", "\u0436", false},
        {"functions, search, filter, search function, unicode char class, uppercase", "search", "\\p{Lu}", "\u0416", true},
        {"functions, search, filter, search function, unicode char class, uppercase", "search", "\\p{Lu}", "1", false},
        {"functions, search, filter, search function, unicode char class, uppercase", "search", "\\p{Lu}", "\u0436\u0416", true},
        {"functions, search, filter, search function, unicode char class negated, uppercase", "search", "\\P{Lu}", "\u0436", true},
        {"functions, search, filter, search function, unicode char class negated, uppercase", "search", "\\P{Lu}", "\u0416", false},
        {"functions, search, filter, search function, unicode char class negated, uppercase", "search", "\\P{Lu}", "1", true},
        {"functions, search, filter, search function, unicode, surrogate pair", "search", "a.b", "a\uD800\uDD01bc", true},
        {"functions, search, filter, search function, unicode, surrogate pair", "search", "a.b", "abc", false},
        {"functions, search, filter, search function, unicode, surrogate pair", "search", "a.b", "1", false},
        {"functions, search, dot matcher on \\u2028", "search", ".", "\u2028", true},
        {"functions, search, dot matcher on \\u2028", "search", ".", "\r\u2028\n", true},
        {"functions, search, dot matcher on \\u2028", "search", ".", "\r", false},
        {"functions, search, dot matcher on \\u2028", "search", ".", "\n", false},
        {"functions, search, dot matcher on \\u2029", "search", ".", "\u2029", true},
        {"functions, search, dot matcher on \\u2029", "search", ".", "\r\u2029\n", true},
        {"functions, search, dot in character class", "search", "a[.b]c", "x abc y", true},
        {"functions, search, dot in character class", "search", "a[.b]c", "x a.c y", true},
        {"functions, search, dot in character class", "search", "a[.b]c", "x axc y", false},
        {"functions, search, escaped dot", "search", "a\\.c", "x abc y", false},
        {"functions, search, escaped dot", "search", "a\\.c", "x a.c y", true},
        {"functions, search, escaped dot", "search", "a\\.c", "x axc y", false},
        {"functions, search, escaped backslash before dot", "search", "a\\\\.c", "x abc y", false},
        {"functions, search, escaped backslash before dot", "search", "a\\\\.c", "x a.c y", false},
        {"functions, search, escaped backslash before dot", "search", "a\\\\.c", "x axc y", false},
        {"functions, search, escaped backslash before dot", "search", "a\\\\.c", "x a\\\u2028c y", true},
        {"functions, search, escaped left square bracket", "search", "a\\[.c", "x abc y", false},
        {"functions, search, escaped left square bracket", "search", "a\\[.c", "x a.c y", false},
        {"functions, search, escaped left square bracket", "search", "a\\[.c", "x a[\u2028c y", true},
        {"functions, search, escaped right square bracket", "search", "a[\\].]c", "x abc y", false},
        {"functions, search, escaped right square bracket", "search", "a[\\].]c", "x a.c y", true},
        {"functions, search, escaped right square bracket", "search", "a[\\].]c", "x a\u2028c y", false},
        {"functions, search, escaped right square bracket", "search", "a[\\].]c", "x a]c y", true},
        {"functions, search, caret is an ordinary character", "search", "^b", "abc", false},
        {"functions, search, caret is an ordinary character", "search", "^b", "bc", false},
        {"functions, search, caret is an ordinary character", "search", "^b", "a^bc", true},
        {"functions, search, dollar is an ordinary character", "search", "b$", "ab", false},
        {"functions, search, dollar is an ordinary character", "search", "b$", "ab$c", true},
        {"functions, search, dollar is an ordinary character", "search", "b$", "b", false},
        {"functions, search, alternation", "search", "ab|cd", "xabx", true},
        {"functions, search, alternation", "search", "ab|cd", "xcdx", true},
        {"functions, search, alternation", "search", "ab|cd", "xacx", false},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a\nb", true},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a\rb", true},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a\tb", true},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a-b", true},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a^b", true},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "anrtb", false},
        {"functions, search, single-char escapes in character class", "search", "[\\n\\r\\t\\-\\^]", "a\\b", false},
        {"whitespace, functions, space between arg and comma", "search", "[a-z]+", "foo", true},
        {"whitespace, functions, space between arg and comma", "search", "[a-z]+", "123", false},
    };

    static Stream<Arguments> cases() {
        return Arrays.stream(CASES).map(Arguments::of);
    }

    @ParameterizedTest(name = "{0}: {1}(\"{3}\", \"{2}\")")
    @MethodSource("cases")
    void agreesWithTheComplianceTestSuite(String test, String function, String regexp, String input,
            boolean expected) {
        IRegexp compiled = IRegexp.compile(regexp).get();
        assertEquals(expected, function.equals("match") ? compiled.matches(input) : compiled.find(input));
    }
}
