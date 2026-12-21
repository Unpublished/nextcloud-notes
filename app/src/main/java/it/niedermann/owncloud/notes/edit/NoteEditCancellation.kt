/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package it.niedermann.owncloud.notes.edit

class NoteEditCancellation {
    private var cancelled = false

    fun cancel() {
        cancelled = true
    }

    fun shouldSave() = !cancelled
}
