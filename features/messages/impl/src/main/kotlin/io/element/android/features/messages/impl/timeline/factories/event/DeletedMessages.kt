/*
 * Copyright (c) 2026 YoloX contributors.
 *
 * SPDX-License-Identifier: AGPL-3.0-only
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.messages.impl.timeline.factories.event

import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.element.android.features.messages.impl.timeline.model.event.TimelineItemEventContent
import io.element.android.features.messages.impl.timeline.model.event.TimelineItemTextBasedContent
import io.element.android.features.messages.impl.timeline.model.event.TimelineItemTextContent
import io.element.android.libraries.di.SessionScope
import io.element.android.libraries.matrix.api.core.EventId
import io.element.android.libraries.yolo.YoloConfig
import io.element.android.services.toolbox.api.strings.StringProvider
import io.element.android.libraries.yolo.R as YoloR

private const val MAX_MESSAGES = 1_000

/**
 * Text of the messages displayed in the timeline, used when the sender deletes them.
 * It stays in memory only: nothing is written on the disk, and everything is forgotten with the process.
 */
@SingleIn(SessionScope::class)
@Inject
class DeletedMessages(
    private val stringProvider: StringProvider,
) {
    private val texts = object : LinkedHashMap<EventId, String>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<EventId, String>?) = size > MAX_MESSAGES
    }

    fun remember(eventId: EventId?, content: TimelineItemEventContent, isOutgoing: Boolean) {
        // Deleting one's own message must really remove it
        if (eventId == null || isOutgoing || content !is TimelineItemTextBasedContent || !YoloConfig.keepDeleted.flow.value) return
        synchronized(texts) { texts[eventId] = content.plainText }
    }

    fun find(eventId: EventId?): TimelineItemEventContent? {
        if (eventId == null || !YoloConfig.keepDeleted.flow.value) return null
        val text = synchronized(texts) { texts[eventId] } ?: return null
        val body = stringProvider.getString(YoloR.string.yolo_deleted_message, text)
        return TimelineItemTextContent(
            body = body,
            htmlDocument = null,
            formattedBody = body,
            isEdited = false,
        )
    }
}
