/*
 * Nextcloud - Android Client
 *
 * SPDX-FileCopyrightText: 2026 Nextcloud GmbH and Nextcloud contributors
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package it.niedermann.owncloud.notes.persistence

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import it.niedermann.owncloud.notes.persistence.entity.Account
import it.niedermann.owncloud.notes.persistence.entity.Note
import it.niedermann.owncloud.notes.shared.model.Capabilities
import it.niedermann.owncloud.notes.shared.model.DBStatus
import it.niedermann.owncloud.notes.shared.model.DBStatus.LOCAL_DELETED
import it.niedermann.owncloud.notes.shared.model.DBStatus.LOCAL_EDITED
import it.niedermann.owncloud.notes.shared.model.DBStatus.VOID
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CancelledNoteSyncTest {
    companion object {
        private const val REMOTE_NOTE_ID = 42L
        private const val SYNCED_MODIFIED = 1L
    }

    private lateinit var database: NotesDatabase
    private var accountId = 0L

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            NotesDatabase::class.java
        ).allowMainThreadQueries().build()
        database.accountDao.insert(Account("https://example.com", "user", "user@example.com", null, Capabilities()))
        accountId = database.accountDao.getAccountByName("user@example.com").id
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun syncResultDoesNotClearCancelledNoteStatus() {
        val noteId = database.noteDao.addNote(createNote(LOCAL_EDITED))
        database.noteDao.updateStatus(noteId, LOCAL_DELETED)
        database.noteDao.updateRemoteId(noteId, REMOTE_NOTE_ID)

        val updatedRows = database.noteDao.updateIfNotModifiedLocallyDuringSync(
            noteId, SYNCED_MODIFIED, "Title", false, null, "content", "excerpt", "content", "", false
        )

        assertEquals(0, updatedRows)
        val note = database.noteDao.getNoteById(noteId)
        assertEquals(LOCAL_DELETED, note.status)
        assertEquals(REMOTE_NOTE_ID, note.remoteId)
    }

    @Test
    fun syncResultUpdatesNoteThatWasNotCancelled() {
        val noteId = database.noteDao.addNote(createNote(LOCAL_EDITED))

        val updatedRows = database.noteDao.updateIfNotModifiedLocallyDuringSync(
            noteId, SYNCED_MODIFIED, "Title", false, null, "content", "excerpt", "content", "", false
        )

        assertEquals(1, updatedRows)
        assertEquals(VOID, database.noteDao.getNoteById(noteId).status)
    }

    private fun createNote(status: DBStatus) =
        Note(
            null,
            Calendar.getInstance(),
            "Title",
            "content",
            "",
            false,
            null
        ).apply {
            this.status = status
            accountId = this@CancelledNoteSyncTest.accountId
        }
}
