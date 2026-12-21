/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package it.niedermann.owncloud.notes.edit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteEditCancellationTest {
    @Test
    fun cancelPreventsFurtherSaves() {
        val cancellation = NoteEditCancellation()

        assertTrue(cancellation.shouldSave())

        cancellation.cancel()

        assertFalse(cancellation.shouldSave())
    }
}
