package com.messages.data

import com.messages.model.FolderType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessagesRepositoryTest {
    @Test
    fun betaModeBlocksSeventhPin() {
        val repo = MessagesRepository()
        val result = repo.togglePin("rbm")
        assertTrue(result is PinResult.LimitReached)
        assertEquals(6, (result as PinResult.LimitReached).maxPins)
    }

    @Test
    fun sendingMessageResurfacesTrashedThread() {
        val repo = MessagesRepository()
        repo.moveToTrash("rbm")
        assertEquals(FolderType.TRASH, repo.conversations.value.first { it.id == "rbm" }.folder)
        repo.sendMessage("rbm", "Resurface me")
        assertEquals(FolderType.INBOX, repo.conversations.value.first { it.id == "rbm" }.folder)
    }

    @Test
    fun editingMessageRecordsEditHistory() {
        val now = 2_000_000L
        val repo = MessagesRepository(SeedData.conversations(now))
        val ok = repo.editMessage("maya", "m2", "Updated MLS note", now)
        assertTrue(ok)
        val msg = repo.conversations.value.first { it.id == "maya" }.messages.first { it.id == "m2" }
        assertTrue(msg.isEdited)
        assertEquals(1, msg.editHistory.size)
    }
}
