package com.project365.app.data

import java.time.LocalDate

enum class HabitCategory(val title: String) {
    NUTRITION("Dinh dưỡng & Tăng cân"),
    HEIGHT("Chiều cao & Phục hồi"),
    GROOMING("Ngoại hình & Skincare")
}

data class HabitItem(
    val id: String,
    val label: String,
    val category: HabitCategory,
    val isCustom: Boolean = false
)

data class ExerciseItem(
    val id: String,
    val name: String,
    val prescription: String,
    val note: String = ""
)

data class WorkoutDay(
    val id: String,
    val shortTitle: String,
    val fullTitle: String,
    val subtitle: String,
    val safetyNote: String? = null,
    val exercises: List<ExerciseItem>
)

data class BodyLogEntry(
    val id: String,
    val date: String, // YYYY-MM-DD
    val weightKg: Float,
    val heightCm: Float? = null,
    val shouldersCm: Float? = null,
    val waistCm: Float? = null,
    val notes: String = ""
)

data class PhaseInfo(
    val number: Int,
    val label: String,
    val targetWeight: Float,
    val description: String
)

data class AppSettings(
    val startDate: String = LocalDate.now().toString(),
    val goalWeightKg: Float = 65.0f,
    val goalHeightCm: Float = 173.0f
)

data class AppState(
    val settings: AppSettings = AppSettings(),
    val habits: List<HabitItem> = DefaultData.defaultHabits,
    // date (YYYY-MM-DD) -> set of completed habit ids
    val habitLogs: Map<String, Set<String>> = emptyMap(),
    val bodyLogs: List<BodyLogEntry> = listOf(DefaultData.baselineBodyLog()),
    val totalWorkoutsCompleted: Int = 0,
    // exerciseId -> checked
    val workoutChecks: Map<String, Boolean> = emptyMap(),
    // exerciseId -> logged weight/reps text
    val workoutNotes: Map<String, String> = emptyMap(),
    val manifesto: String = "Mình làm điều này để xây dựng kỷ luật, vóc dáng V-Taper cân đối, tối ưu chiều cao tự nhiên và trở thành phiên bản tự tin nhất sau 365 ngày.",
    val quoteIndex: Int = 0
)
