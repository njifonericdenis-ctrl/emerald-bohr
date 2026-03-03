package com.gradeengine

import com.gradeengine.engine.GradeCalculator
import com.gradeengine.model.Assignment
import com.gradeengine.model.CalculationResult
import com.gradeengine.model.Category
import com.gradeengine.model.Course

fun main() {
    println("=====================================================")
    println("              GRADE ENGINE TEST APP                  ")
    println("=====================================================")

    val course = Course(
        name = "Computer Science 101",
        gpaScale = "4.0",
        categories = listOf(
            Category(
                name = "Exams",
                weight = 0.60,
                assignments = listOf(
                    Assignment("Midterm", 85.0, 100.0),
                    Assignment("Final", 90.0, 100.0)
                )
            ),
            Category(
                name = "Homework",
                weight = 0.40,
                assignments = listOf(
                    Assignment("HW1", 100.0, 100.0),
                    Assignment("HW2", 95.0, 100.0),
                    Assignment("HW3", 80.0, 100.0)
                )
            )
        )
    )

    println("Loaded Course: ${course.name}")
    println("Using GPA Scale: ${course.gpaScale}")
    println("-----------------------------------------------------")

    for (cat in course.categories) {
        println("Category: ${cat.name} (Weight: ${cat.weight * 100}%)")
        for (a in cat.assignments) {
            println("  - ${a.name}: ${a.score}/${a.totalPoints} -> ${a.percentage}%")
        }
        println("  -> Category Average: ${cat.averagePercentage}%")
    }

    println("-----------------------------------------------------")
    println("Calculating Final Grade...")
    
    val result = GradeCalculator.calculateWeightedGrade(course)
    
    when (result) {
        is CalculationResult.Success -> {
            println("Final Grade : ${"%.2f".format(java.util.Locale.US, result.gradePercentage)}%")
            println("Letter Grade: ${result.letterGrade}")
            println("GPA         : ${result.gpa}")
        }
        is CalculationResult.Error -> println("ERROR: ${result.message}")
        CalculationResult.Pending -> println("Pending: Not enough data.")
    }
    
    println("=====================================================")
}
