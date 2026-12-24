package com.messages.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessagingModelsTest {
    @Test
    fun editWindowExpiresAfterFifteenMinutes() {
        val sentAt = 1_000_000L
        val msg = MessageItem(
            id = "m1",
            isOutgoing = true,
            text = "Hello",
            timestampLabel = "9:00 PM",
            sentEpochMs = sentAt
        )
        assertTrue(msg.canEdit(sentAt + 14 * 60 * 1000L))
        assertFalse(msg.canEdit(sentAt + 16 * 60 * 1000L))
    }

    @Test
    fun deletedMessagesCannotBeEdited() {
        val msg = MessageItem(
            id = "m2",
            isOutgoing = true,
            text = "Oops",
            timestampLabel = "9:01 PM",
            sentEpochMs = 1_000_000L,
            isDeletedForEveryone = true
        )
        assertFalse(msg.canEdit(1_000_500L))
    }
}
