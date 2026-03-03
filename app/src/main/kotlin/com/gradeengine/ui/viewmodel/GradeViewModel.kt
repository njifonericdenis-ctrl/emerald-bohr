package com.gradeengine.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.gradeengine.engine.GradeCalculator
import com.gradeengine.engine.InputValidator
import com.gradeengine.engine.WhatIfAnalyzer
import com.gradeengine.model.Assignment
import com.gradeengine.model.CalculationResult
import com.gradeengine.model.Category
import com.gradeengine.model.Course
import com.gradeengine.model.GradeSnapshot
import com.gradeengine.persistence.CourseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GradeUiState(
    val course: Course = Course("My Course"),
    val calculationResult: CalculationResult = CalculationResult.Pending,
    val whatIfResult: WhatIfAnalyzer.WhatIfResult? = null,
    val blurRadius: Float = 20f,   // dp, user-adjustable
    val errorMessage: String? = null
)

/**
 * ViewModel with auto-save and auto-load using the app's internal files directory.
 * Extends AndroidViewModel so it can access Application context for file paths.
 *
 * Save location: /data/data/com.gradeengine/files/course.json  (private to the app)
 */
class GradeViewModel(application: Application) : AndroidViewModel(application) {

    private val coursesDir: java.io.File
        get() = java.io.File(getApplication<Application>().filesDir, "courses").also { it.mkdirs() }

    private val saveFile: String
        get() {
            val name = _uiState.value.course.name.trim().replace(" ", "_")
            return java.io.File(coursesDir, "$name.json").absolutePath
        }

    private val _uiState = MutableStateFlow(GradeUiState())
    val uiState: StateFlow<GradeUiState> = _uiState.asStateFlow()

    init {
        // Auto-load saved course on startup
        viewModelScope.launch {
            val saved = CourseRepository.load(saveFile)
            if (saved != null) {
                _uiState.update { it.copy(course = saved) }
                recalculate()
            }
        }
    }

    // ─── Course Name ──────────────────────────────────────────────────────────

    fun setCourseName(name: String) {
        _uiState.update { it.copy(course = it.course.copy(name = name)) }
        autoSave()
    }

    fun setGpaScale(scale: String) {
        _uiState.update { state ->
            state.copy(course = state.course.copy(gpaScale = scale))
        }
        recalculate()
        autoSave()
    }

    // ─── Categories ──────────────────────────────────────────────────────────

    fun addCategory(name: String, weightPercent: Double): Boolean {
        val weight = weightPercent / 100.0
        InputValidator.validateCategoryWeight(weight)?.let {
            _uiState.update { s -> s.copy(errorMessage = it.message) }
            return false
        }
        val newCategories = _uiState.value.course.categories + Category(name, weight)
        _uiState.update { it.copy(course = it.course.copy(categories = newCategories), errorMessage = null) }
        recalculate()
        autoSave()
        return true
    }

    fun removeCategory(index: Int) {
        val cats = _uiState.value.course.categories.toMutableList()
        if (index in cats.indices) { cats.removeAt(index) }
        _uiState.update { it.copy(course = it.course.copy(categories = cats)) }
        recalculate()
        autoSave()
    }

    // ─── Assignments ──────────────────────────────────────────────────────────

    fun addAssignment(categoryIndex: Int, name: String, score: Double, totalPoints: Double): Boolean {
        val assignment = Assignment(name, score, totalPoints)
        InputValidator.validateAssignment(assignment)?.let {
            _uiState.update { s -> s.copy(errorMessage = it.message) }
            return false
        }
        val cats = _uiState.value.course.categories.mapIndexed { i, cat ->
            if (i == categoryIndex) cat.copy(assignments = cat.assignments + assignment) else cat
        }
        _uiState.update { it.copy(course = it.course.copy(categories = cats), errorMessage = null) }
        recalculate()
        autoSave()
        return true
    }

    fun removeAssignment(categoryIndex: Int, assignmentIndex: Int) {
        val cats = _uiState.value.course.categories.mapIndexed { i, cat ->
            if (i == categoryIndex) {
                val asgn = cat.assignments.toMutableList()
                if (assignmentIndex in asgn.indices) asgn.removeAt(assignmentIndex)
                cat.copy(assignments = asgn)
            } else cat
        }
        _uiState.update { it.copy(course = it.course.copy(categories = cats)) }
        recalculate()
        autoSave()
    }

    // ─── What-If ─────────────────────────────────────────────────────────────

    fun runWhatIf(targetGrade: Double, upcomingWeightPercent: Double, upcomingTotalPts: Double) {
        val result = WhatIfAnalyzer.requiredScore(
            course = _uiState.value.course,
            targetGrade = targetGrade,
            upcomingWeight = upcomingWeightPercent / 100.0,
            upcomingTotalPts = upcomingTotalPts
        )
        _uiState.update { it.copy(whatIfResult = result) }
    }

    fun clearWhatIf() = _uiState.update { it.copy(whatIfResult = null) }

    // ─── Blur ────────────────────────────────────────────────────────────────

    fun setBlurRadius(dp: Float) = _uiState.update { it.copy(blurRadius = dp) }

    // ─── Persistence ─────────────────────────────────────────────────────────

    /** Manually save the current course to [directory]/[courseName].json */
    fun saveCourse(directory: String) {
        val path = "$directory/${_uiState.value.course.name.replace(" ", "_")}.json"
        CourseRepository.save(_uiState.value.course, path)
    }

    /** Manually load a course from an explicit [filePath] */
    fun loadCourse(filePath: String) {
        val course = CourseRepository.load(filePath) ?: return
        _uiState.update { it.copy(course = course) }
        recalculate()
    }

    /** Called automatically on every state mutation — saves to the app's internal storage. */
    private fun autoSave() {
        viewModelScope.launch {
            CourseRepository.save(_uiState.value.course, saveFile)
        }
    }

    // ─── Internal ────────────────────────────────────────────────────────────

    private fun recalculate() {
        val result = GradeCalculator.calculateWeightedGrade(_uiState.value.course)
        
        val currentCourse = _uiState.value.course
        val newHistory = if (result is CalculationResult.Success) {
            val lastGrade = currentCourse.history.lastOrNull()?.gradePercentage
            if (lastGrade != result.gradePercentage) {
                currentCourse.history + GradeSnapshot(System.currentTimeMillis(), result.gradePercentage)
            } else {
                currentCourse.history
            }
        } else {
            currentCourse.history
        }

        _uiState.update { 
            it.copy(
                course = it.course.copy(history = newHistory),
                calculationResult = result
            ) 
        }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null) }
}
