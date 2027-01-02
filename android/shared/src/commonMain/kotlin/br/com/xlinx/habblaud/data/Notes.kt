package br.com.xlinx.habblaud.data

import io.ktor.http.HttpMethod
import io.ktor.http.encodeURLPathPart
import kotlinx.serialization.json.*

internal data class Note(val id: String, val text: String, val source: String, val createdAt: Long, val updatedAt: Long)

internal const val NOTE_MAX_TEXT = 20_000

private fun JsonObject.note() = Note(
    getValue("id").jsonPrimitive.content,
    getValue("text").jsonPrimitive.content,
    getValue("source").jsonPrimitive.content,
    getValue("createdAt").jsonPrimitive.long,
    getValue("updatedAt").jsonPrimitive.long,
)

internal suspend fun HabblaudApi.notes(): List<Note> =
    parseJsonObject(request("/api/notes")).getValue("notes").jsonArray.map { it.jsonObject.note() }

internal suspend fun HabblaudApi.createNote(text: String, spoken: Boolean): Note =
    parseJsonObject(request("/api/notes",
        buildJsonObject { put("text", text); put("source", if (spoken) "spoken" else "typed") })).note()

internal suspend fun HabblaudApi.editNote(id: String, text: String): Note =
    parseJsonObject(request("/api/notes/${id.encodeURLPathPart()}", buildJsonObject { put("text", text) }, HttpMethod.Put)).note()

internal suspend fun HabblaudApi.deleteNote(id: String) {
    request("/api/notes/${id.encodeURLPathPart()}", buildJsonObject {}, HttpMethod.Delete)
}
