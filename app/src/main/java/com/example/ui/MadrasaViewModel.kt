package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.translation.Language
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Home : Screen()
    data class ProfileDetails(val profileId: String) : Screen()
    object LoginSelect : Screen()
    object StudentLogin : Screen()
    object AdminLogin : Screen()
    data class StudentDashboard(val studentId: String) : Screen()
    object AdminDashboard : Screen()
    object AddStudent : Screen()
    data class EditStudent(val studentId: String) : Screen()
    object ManageAttendance : Screen()
    object ManageLessons : Screen()
    object ManageNamaz : Screen()
    object FinanceModule : Screen()
    object AnalyticsDashboard : Screen()
}

class MadrasaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MadrasaRepository(application)

    // Language & Theme states
    var currentLanguage = MutableStateFlow(Language.UR)
        private set

    var isDarkMode = MutableStateFlow(false)
        private set

    // Navigation state
    var currentScreen = MutableStateFlow<Screen>(Screen.Home)
        private set

    private val navigationStack = mutableListOf<Screen>()

    // Notification / Toast simulations
    var notificationMessage = MutableStateFlow<String?>(null)
        private set

    var isOfflineSyncEnabled = MutableStateFlow(true)
        private set

    // Database Streams
    val students: StateFlow<List<Student>> = repository.getAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val finances: StateFlow<List<Finance>> = repository.getAllFinance()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selection/Filters
    var selectedDate = MutableStateFlow("2026-06-04")
        private set

    var searchQuery = MutableStateFlow("")
        private set

    // Active searches
    val searchedStudents: StateFlow<List<Student>> = searchQuery
        .debounce(300)
        .flatMapLatest { q ->
            if (q.isEmpty()) {
                repository.getAllStudents()
            } else {
                repository.searchStudents(q)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Direct state fields
    var loggedInStudent = MutableStateFlow<Student?>(null)
        private set
    var isAdminLoggedIn = MutableStateFlow(false)
        private set

    init {
        // Pre-populate data if DB is empty
        repository.preseedDatabaseIfEmpty(viewModelScope)
    }

    // Helper functions
    fun setLanguage(lang: Language) {
        currentLanguage.value = lang
    }

    fun toggleDarkMode() {
        isDarkMode.value = !isDarkMode.value
    }

    fun setOfflineSync(enabled: Boolean) {
        isOfflineSyncEnabled.value = enabled
        if (enabled) {
            triggerNotification(if (currentLanguage.value == Language.UR) "حاضری اور مالیاتی مطابقت پذیری آن لائن ہو گئی!" else "Online synchronization enabled!")
        }
    }

    fun navigateTo(screen: Screen) {
        navigationStack.add(currentScreen.value)
        currentScreen.value = screen
    }

    fun goBack(): Boolean {
        if (navigationStack.isNotEmpty()) {
            currentScreen.value = navigationStack.removeAt(navigationStack.size - 1)
            return true
        }
        if (currentScreen.value != Screen.Home) {
            currentScreen.value = Screen.Home
            return true
        }
        return false
    }

    fun triggerNotification(msg: String) {
        notificationMessage.value = msg
        viewModelScope.launch {
            kotlinx.coroutines.delay(3500)
            if (notificationMessage.value == msg) {
                notificationMessage.value = null
            }
        }
    }

    fun clearNotification() {
        notificationMessage.value = null
    }

    // Operations
    fun loginAsStudent(studentId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val student = repository.getStudentById(studentId)
            if (student != null) {
                loggedInStudent.value = student
                isAdminLoggedIn.value = false
                navigateTo(Screen.StudentDashboard(studentId))
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun loginAsAdmin(password: String, onResult: (Boolean) -> Unit) {
        if (password == "admin123") {
            isAdminLoggedIn.value = true
            loggedInStudent.value = null
            navigateTo(Screen.AdminDashboard)
            onResult(true)
        } else {
            onResult(false)
        }
    }

    fun logout() {
        loggedInStudent.value = null
        isAdminLoggedIn.value = false
        currentScreen.value = Screen.Home
        navigationStack.clear()
    }

    // Student administration
    fun addNewStudent(student: Student) {
        viewModelScope.launch {
            repository.insertStudent(student)
            triggerNotification(
                if (currentLanguage.value == Language.UR) 
                    "طالب علم ${student.name} کامیابی سے شامل کر دیا گیا!" 
                else 
                    "Student ${student.name} added successfully!"
            )
        }
    }

    fun deleteStudent(id: String) {
        viewModelScope.launch {
            repository.deleteStudentById(id)
            triggerNotification(
                if (currentLanguage.value == Language.UR) "طالب علم حذف کر دیا گیا!" else "Student deleted!"
            )
        }
    }

    // Attendance
    fun markAttendance(studentId: String, status: String) {
        viewModelScope.launch {
            repository.insertAttendance(
                Attendance(studentId = studentId, date = selectedDate.value, status = status)
            )
        }
    }

    fun getStudentAttendance(studentId: String): Flow<List<Attendance>> {
        return repository.getAttendanceForStudent(studentId)
    }

    // Lessons Report Actions
    fun addLessonReport(report: LessonReport) {
        viewModelScope.launch {
            repository.insertLessonReport(report)
            triggerNotification(
                if (currentLanguage.value == Language.UR) "سبق کی رپورٹ محفوظ کرلی گئی!" else "Lesson report saved!"
            )
        }
    }

    fun getLessonsForStudent(studentId: String): Flow<List<LessonReport>> {
        return repository.getLessonsForStudent(studentId)
    }

    fun getLatestLessonForStudent(studentId: String): Flow<LessonReport?> {
        return repository.getLatestLessonForStudent(studentId)
    }

    // Namaz Record actions
    fun addNamazRecord(record: NamazRecord) {
        viewModelScope.launch {
            repository.insertNamazRecord(record)
            triggerNotification(
                if (currentLanguage.value == Language.UR) "نماز کا ریکارڈ محفوظ ہو گیا!" else "Namaz record updated!"
            )
        }
    }

    fun getNamazForStudent(studentId: String): Flow<List<NamazRecord>> {
        return repository.getNamazForStudent(studentId)
    }

    fun getLatestNamazForStudent(studentId: String): Flow<NamazRecord?> {
        return repository.getLatestNamazForStudent(studentId)
    }

    // Attendance Lists (Today)
    val todayAttendance: Flow<List<Attendance>> = selectedDate.flatMapLatest { date ->
        repository.getAttendanceForDate(date)
    }

    // Finance Actions
    fun recordFinance(finance: Finance) {
        viewModelScope.launch {
            repository.insertFinance(finance)
            triggerNotification(
                if (currentLanguage.value == Language.UR) "مالیاتی اندراج درج کر لیا گیا!" else "Financial transaction recorded!"
            )
        }
    }

    fun deleteFinance(id: Int) {
        viewModelScope.launch {
            repository.deleteFinanceById(id)
            triggerNotification(
                if (currentLanguage.value == Language.UR) "مالیاتی اندراج منسوخ کر دیا گیا!" else "Transaction deleted!"
            )
        }
    }

    // Extra Simulators
    fun performBackup() {
        triggerNotification(
            if (currentLanguage.value == Language.UR) "مکمل بیک اپ فائل ڈاؤن لوڈ فولڈر میں محفوظ ہو گئی!" else "Full backup saved to download folder!"
        )
    }

    fun performRestore() {
        triggerNotification(
            if (currentLanguage.value == Language.UR) "مقامی ڈیٹا بیس کامیابی سے بحال کر دیا گیا!" else "Local database restored from backup!"
        )
    }

    fun triggerOfflineSync() {
        triggerNotification(
            if (currentLanguage.value == Language.UR) "مقامی مطابقت پذیری مکمل ہو گئی!" else "Offline database synced!"
        )
    }

    fun updateSelectedDate(date: String) {
        selectedDate.value = date
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }
}
