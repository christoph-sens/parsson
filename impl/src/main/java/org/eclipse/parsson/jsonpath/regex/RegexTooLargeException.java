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

/**
 * Thrown for a valid I-Regexp that exceeds a limit of this implementation. The caller turns it into a
 * {@code JsonException}: the limit must not look like an expression that does not match.
 */
public final class RegexTooLargeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** Message key for more automaton instructions than allowed. */
    static final String SIZE = "path.limit.regex.size";
    /** Message key for more nested groups than allowed. */
    static final String NESTING = "path.limit.regex.nesting";

    private final String messageKey;
    private final int limit;

    RegexTooLargeException(String messageKey, int limit) {
        super(messageKey + ": " + limit, null, false, false);
        this.messageKey = messageKey;
        this.limit = limit;
    }

    /**
     * Returns the key of the message that describes the limit, with the limit as its argument.
     *
     * @return the message key
     */
    public String messageKey() {
        return messageKey;
    }

    /**
     * Returns the limit that the expression exceeds.
     *
     * @return the limit
     */
    public int limit() {
        return limit;
    }
}
