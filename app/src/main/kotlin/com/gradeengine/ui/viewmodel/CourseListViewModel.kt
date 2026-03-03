package com.gradeengine.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.gradeengine.model.Course
import com.gradeengine.persistence.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

/**
 * Manages the list of all saved courses.
 * Each course is stored as its own JSON file inside [coursesDir].
 *
 * This ViewModel is activity-scoped (shared between CourseListScreen and
 * the rest of the graph) so changes are immediately reflected everywhere.
 */
class CourseListViewModel(application: Application) : AndroidViewModel(application) {

    /** Private directory: /data/data/com.gradeengine/files/courses/ */
    val coursesDir: File
        get() = File(getApplication<Application>().filesDir, "courses").also { it.mkdirs() }

    private val _courseNames = MutableStateFlow<List<String>>(emptyList())
    val courseNames: StateFlow<List<String>> = _courseNames.asStateFlow()

    init { refresh() }

    /** Re-reads the courses directory and updates [courseNames]. */
    fun refresh() {
        _courseNames.value = coursesDir
            .listFiles { f -> f.extension == "json" }
            ?.map { it.nameWithoutExtension.replace("_", " ") }
            ?.sorted()
            ?: emptyList()
    }

    /**
     * Creates a new course file and refreshes the list.
     * @return `true` if created, `false` if name is blank or already exists.
     */
    fun createCourse(name: String): Boolean {
        if (name.isBlank()) return false
        val file = File(coursesDir, safeName(name))
        if (file.exists()) return false
        CourseRepository.save(Course(name.trim()), file.absolutePath)
        refresh()
        return true
    }

    /** Deletes the course's JSON file and refreshes the list. */
    fun deleteCourse(name: String) {
        File(coursesDir, safeName(name)).delete()
        refresh()
    }

    /** Returns the absolute path to a course file given its display name. */
    fun filePathFor(name: String) = File(coursesDir, safeName(name)).absolutePath

    private fun safeName(name: String) = "${name.trim().replace(" ", "_")}.json"
}
