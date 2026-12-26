package com.monostudio.launcher.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/** Small local project store for the first usable Creative Studio milestone. */
class StudioProjectStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("mono_studio_projects", Context.MODE_PRIVATE)

    fun allProjects(): List<StudioProject> = runCatching {
        val array = JSONArray(preferences.getString(KEY_PROJECTS, "[]"))
        buildList {
            for (index in 0 until array.length()) {
                array.optJSONObject(index)?.let { add(it.toProject()) }
            }
        }.sortedByDescending { it.updatedAt }
    }.getOrDefault(emptyList())

    fun createProject(name: String): StudioProject {
        val project = StudioProject(
            id = UUID.randomUUID().toString(),
            name = name.trim().ifBlank { "تصميم جديد" },
            updatedAt = System.currentTimeMillis()
        )
        saveProject(project)
        return project
    }

    fun saveProject(project: StudioProject) {
        val current = allProjects().filterNot { it.id == project.id }
        val updated = project.copy(updatedAt = System.currentTimeMillis())
        val array = JSONArray()
        (current + updated).forEach { array.put(it.toJson()) }
        preferences.edit().putString(KEY_PROJECTS, array.toString()).apply()
    }

    fun deleteProject(projectId: String) {
        val array = JSONArray()
        allProjects().filterNot { it.id == projectId }.forEach { array.put(it.toJson()) }
        preferences.edit().putString(KEY_PROJECTS, array.toString()).apply()
    }

    private fun JSONObject.toProject(): StudioProject {
        val itemArray = optJSONArray("items") ?: JSONArray()
        val items = buildList {
            for (index in 0 until itemArray.length()) {
                itemArray.optJSONObject(index)?.let { add(it.toStudioItem()) }
            }
        }
        return StudioProject(
            id = optString("id", UUID.randomUUID().toString()),
            name = optString("name", "تصميم جديد"),
            updatedAt = optLong("updatedAt", 0L),
            items = items
        )
    }

    private fun JSONObject.toStudioItem(): StudioItem {
        val kind = runCatching {
            StudioItemKind.valueOf(optString("kind", StudioItemKind.TEXT.name))
        }.getOrDefault(StudioItemKind.TEXT)
        return StudioItem(
            id = optString("id", UUID.randomUUID().toString()),
            kind = kind,
            text = optString("text", "نص جديد"),
            x = optDouble("x", 0.12).toFloat(),
            y = optDouble("y", 0.18).toFloat(),
            width = optDouble("width", 0.76).toFloat(),
            height = optDouble("height", 0.12).toFloat(),
            fontSize = optDouble("fontSize", 24.0).toFloat()
        )
    }

    private fun StudioProject.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("updatedAt", updatedAt)
        put("items", JSONArray().apply { items.forEach { put(it.toJson()) } })
    }

    private fun StudioItem.toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("kind", kind.name)
        put("text", text)
        put("x", x.toDouble())
        put("y", y.toDouble())
        put("width", width.toDouble())
        put("height", height.toDouble())
        put("fontSize", fontSize.toDouble())
    }

    private companion object {
        const val KEY_PROJECTS = "projects_json"
    }
}

data class StudioProject(
    val id: String,
    val name: String,
    val updatedAt: Long = System.currentTimeMillis(),
    val items: List<StudioItem> = emptyList()
)

data class StudioItem(
    val id: String = UUID.randomUUID().toString(),
    val kind: StudioItemKind,
    val text: String,
    val x: Float = 0.12f,
    val y: Float = 0.18f,
    val width: Float = 0.76f,
    val height: Float = 0.12f,
    val fontSize: Float = 24f
)

enum class StudioItemKind {
    TEXT,
    RECTANGLE,
    CIRCLE,
    CLOCK
}
