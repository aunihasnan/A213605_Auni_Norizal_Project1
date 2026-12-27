
package com.example.a213605_aunifatinahbintinorhasnan_norizal_lab4

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.State
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class FocusViewModel : ViewModel() {

    private fun getTodayDateKey(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Calendar.getInstance().time)
    }

    // ==========================================
    // CURRENT SESSION
    // ==========================================

    private val _session = mutableStateOf(FocusSession())
    val session: State<FocusSession> = _session

    // ==========================================
    // COMPLETED SESSIONS
    // ==========================================

    private val _completedSessions =
        mutableStateOf<List<FocusSession>>(emptyList())

    val completedSessions: State<List<FocusSession>> =
        _completedSessions

    // Store the date each session was completed
    private val _completedSessionDates =
        mutableStateOf<List<String>>(emptyList())

    // Total completed sessions
    val totalCompletedSessions: Int
        get() = _completedSessions.value.size

    // Total study time
    val totalStudyTimeSeconds: Int
        get() = _completedSessions.value.sumOf { it.durationSeconds }

    // ==========================================
    // FLOWER COLLECTION
    // ==========================================

    private val springFlowers = listOf(
        "Sunflower",
        "Tulip",
        "Cherry Blossom",
        "Lavender",
        "Peony"
    )

    // All flowers collected permanently
    private val _collectedFlowers =
        mutableStateOf<List<String>>(emptyList())

    val collectedFlowers: State<List<String>> =
        _collectedFlowers

    // Flowers earned today
    private val _todayFlowers =
        mutableStateOf<List<String>>(emptyList())

    val todayFlowers: State<List<String>> =
        _todayFlowers

    // Track the date of today's rewards
    private var rewardDate = getTodayDateKey()

    // ==========================================
    // TODAY'S STUDY TIME
    // ==========================================

    val todayStudyTimeSeconds: Int
        get() {
            val today = getTodayDateKey()

            return _completedSessions.value
                .zip(_completedSessionDates.value)
                .filter { (_, date) -> date == today }
                .sumOf { (session, _) ->
                    session.durationSeconds
                }
        }

    // Today's study minutes
    val todayStudyMinutes: Int
        get() = todayStudyTimeSeconds / 60

    // Number of flowers earned today
    val flowersEarnedToday: Int
        get() = todayStudyTimeSeconds / 3600

    // Minutes until the next flower
    val minutesUntilNextFlower: Int
        get() {
            val remainingSeconds =
                3600 - (todayStudyTimeSeconds % 3600)

            return remainingSeconds / 60
        }

    // Progress toward the next flower (0.0 to 1.0)
    val nextFlowerProgress: Float
        get() {
            val progressSeconds =
                todayStudyTimeSeconds % 3600

            return progressSeconds / 3600f
        }

    // ==========================================
    // UPDATE CURRENT SESSION
    // ==========================================

    fun updateSession(
        title: String,
        category: String,
        durationSeconds: Int
    ) {
        _session.value = FocusSession(
            title = title,
            category = category,
            durationSeconds = durationSeconds
        )
    }

    fun updateTitle(title: String) {
        _session.value =
            _session.value.copy(title = title)
    }

    fun updateCategory(category: String) {
        _session.value =
            _session.value.copy(category = category)
    }

    fun updateDuration(durationSeconds: Int) {
        _session.value =
            _session.value.copy(
                durationSeconds = durationSeconds
            )
    }

    // ==========================================
    // COMPLETE SESSION
    // ==========================================

    fun completeSession() {

        val today = getTodayDateKey()

        // Reset today's flowers when a new day begins
        if (rewardDate != today) {
            _todayFlowers.value = emptyList()
            rewardDate = today
        }

        val completedSession = _session.value.copy()

        // Save completed session
        _completedSessions.value =
            _completedSessions.value + completedSession

        // Save completion date
        _completedSessionDates.value =
            _completedSessionDates.value + today

        // Update flower rewards
        updateFlowerRewards()
    }

    // ==========================================
    // FLOWER REWARD LOGIC
    // ==========================================

    private fun updateFlowerRewards() {

        // Calculate today's completed study hours
        val totalHoursToday =
            todayStudyTimeSeconds / 3600

        // Calculate total completed study hours
        // across the user's entire study journey
        val totalHoursOverall =
            totalStudyTimeSeconds / 3600

        // Award today's flowers for every completed hour
        while (_todayFlowers.value.size < totalHoursToday) {

            val dailyFlowerIndex =
                _todayFlowers.value.size % springFlowers.size

            val dailyFlower =
                springFlowers[dailyFlowerIndex]

            // Add today's reward
            _todayFlowers.value =
                _todayFlowers.value + dailyFlower
        }

        // Unlock permanent collection based on
        // total study hours across all days
        for (hour in 1..totalHoursOverall) {

            val flowerIndex =
                (hour - 1) % springFlowers.size

            val flower =
                springFlowers[flowerIndex]

            // Add flower permanently if not already collected
            if (flower !in _collectedFlowers.value) {
                _collectedFlowers.value =
                    _collectedFlowers.value + flower
            }
        }
    }

    // ==========================================
    // STUDY TASKS
    // ==========================================

    private val _studyTasks =
        mutableStateOf<List<StudyTask>>(emptyList())

    val studyTasks: State<List<StudyTask>> =
        _studyTasks

    // Add a new study task
    fun addStudyTask(
        title: String,
        subject: String,
        priority: String,
        deadline: String
    ) {
        val newTask = StudyTask(
            id = (_studyTasks.value.maxOfOrNull { it.id } ?: 0) + 1,
            title = title,
            subject = subject,
            priority = priority,
            deadline = deadline
        )

        _studyTasks.value =
            _studyTasks.value + newTask
    }

    // Mark task as completed or incomplete
    fun toggleTaskCompletion(taskId: Int) {
        _studyTasks.value =
            _studyTasks.value.map { task ->
                if (task.id == taskId) {
                    task.copy(
                        isCompleted = !task.isCompleted
                    )
                } else {
                    task
                }
            }
    }

    // Delete a study task
    fun deleteStudyTask(taskId: Int) {
        _studyTasks.value =
            _studyTasks.value.filter { task ->
                task.id != taskId
            }
    }
}
