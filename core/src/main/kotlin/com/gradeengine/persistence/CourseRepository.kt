package com.gradeengine.persistence

import com.gradeengine.model.Course
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

/**
 * Handles saving and loading [Course] objects from the local file system as JSON.
 *
 * Uses [kotlinx.serialization] — no external Gson/Moshi dependency needed.
 */
object CourseRepository {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    /**
     * Serializes [course] and writes it to [filePath].
     *
     * @throws IOException if the file cannot be written.
     */
    fun save(course: Course, filePath: String) {
        val file = File(filePath)
        file.parentFile?.mkdirs()
        file.writeText(json.encodeToString(course))
    }

    /**
     * Deserializes a [Course] from [filePath].
     *
     * @return The loaded [Course], or `null` if the file does not exist or is malformed.
     */
    fun load(filePath: String): Course? {
        val file = File(filePath)
        if (!file.exists()) return null
        return try {
            json.decodeFromString<Course>(file.readText())
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Returns the list of `.json` files in [directoryPath] that could be course files.
     */
    fun listSaved(directoryPath: String): List<String> {
        val dir = File(directoryPath)
        if (!dir.isDirectory) return emptyList()
        return dir.listFiles { f -> f.extension == "json" }
            ?.map { it.name }
            ?: emptyList()
    }
}
