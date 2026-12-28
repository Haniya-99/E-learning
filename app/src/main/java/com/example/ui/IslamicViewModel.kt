package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.*
import com.example.util.HijriCalendarHelper
import com.example.util.HijriDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class IslamicViewModel(application: Application) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        IslamicDatabase::class.java,
        "noor_al_jannah_db_v1"
    )
        .fallbackToDestructiveMigration()
        .build()

    private val repository = IslamicRepository(database.dao())

    // --- Persisted Settings ---
    private val prefs = application.getSharedPreferences("noor_al_jannah_settings", Context.MODE_PRIVATE)

    val darkThemeEnabled = MutableStateFlow(prefs.getBoolean("pref_dark_theme", true))
    val appLanguage = MutableStateFlow(prefs.getString("pref_language", "am") ?: "am")

    fun toggleTheme() {
        val next = !darkThemeEnabled.value
        darkThemeEnabled.value = next
        prefs.edit().putBoolean("pref_dark_theme", next).apply()
    }

    fun setLanguage(lang: String) {
        appLanguage.value = lang
        prefs.edit().putString("pref_language", lang).apply()
    }

    // --- Core Database Flows ---
    val allNotes: StateFlow<List<UserNote>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookmarks: StateFlow<List<LessonBookmark>> = repository.allBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProgress: StateFlow<List<LessonProgress>> = repository.allProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDhikrCounts: StateFlow<List<DhikrCount>> = repository.allDhikrCounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- State Variables ---
    val currentTab = MutableStateFlow(0) // 0: Dashboard, 1: Courses, 2: Devotional, 3: Support Charity, 4: Contact

    val courseSearchQuery = MutableStateFlow("")
    val courseCategoryFilter = MutableStateFlow("All")

    private val _selectedCourse = MutableStateFlow<Course?>(null)
    val selectedCourse: StateFlow<Course?> = _selectedCourse.asStateFlow()

    private val _selectedUstadh = MutableStateFlow<Ustadh?>(null)
    val selectedUstadh: StateFlow<Ustadh?> = _selectedUstadh.asStateFlow()

    private val _selectedLesson = MutableStateFlow<Lesson?>(null)
    val selectedLesson: StateFlow<Lesson?> = _selectedLesson.asStateFlow()

    // --- Simulated Audio Player State ---
    val isPlaying = MutableStateFlow(false)
    val playbackProgress = MutableStateFlow(0) // in seconds
    private var playbackJob: Job? = null

    // --- Active Note Editor ---
    val activeNoteText = MutableStateFlow("")
    private val _isSavingNote = MutableStateFlow(false)
    val isSavingNote: StateFlow<Boolean> = _isSavingNote.asStateFlow()

    // --- Hijri & Notification Alerts ---
    val systemTimeMillis = MutableStateFlow(System.currentTimeMillis())
    val todayHijri = systemTimeMillis.map { HijriCalendarHelper.getHijriDate(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HijriCalendarHelper.getHijriDate(System.currentTimeMillis()))

    val todayAlerts = systemTimeMillis.map { HijriCalendarHelper.checkFastingTriggers(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Hydrate default Dhikr list if empty
        viewModelScope.launch {
            repository.allDhikrCounts.first().let { counts ->
                if (counts.isEmpty()) {
                    repository.saveDhikrCount(DhikrCount("SubhanAllah (Allah is Pure)", 0, 100))
                    repository.saveDhikrCount(DhikrCount("Alhamdulillah (Praise be to Allah)", 0, 100))
                    repository.saveDhikrCount(DhikrCount("Allahu Akbar (Allah is Greatest)", 0, 100))
                    repository.saveDhikrCount(DhikrCount("Astaghfirullah (I seek Allah's forgiveness)", 0, 100))
                }
            }
        }
    }

    // --- Navigation & Course Detail Control ---
    fun clearSelectedCourse() {
        _selectedCourse.value = null
        _selectedUstadh.value = null
        _selectedLesson.value = null
        stopAudio()
    }

    fun selectCourse(course: Course) {
        _selectedCourse.value = course
        _selectedUstadh.value = course.teachers.firstOrNull()
        _selectedLesson.value = null
        stopAudio()
        activeNoteText.value = ""
        
        // Auto-select bookmark if user was here previously
        viewModelScope.launch {
            val bookmark = repository.getBookmarkForCourse(course.id).firstOrNull()
            if (bookmark != null) {
                // Generate lessons for this course and find the bookmarked one
                val lessons = IslamicCourseProvider.getLessonsForCourse(course.id, bookmark.ustadhName)
                val lesson = lessons.firstOrNull { it.id == bookmark.lessonId }
                if (lesson != null) {
                    _selectedLesson.value = lesson
                    playbackProgress.value = bookmark.audioPosition
                    val matchedUstadh = course.teachers.firstOrNull { it.name == bookmark.ustadhName }
                    if (matchedUstadh != null) {
                        _selectedUstadh.value = matchedUstadh
                    }
                }
            }
        }
    }

    fun selectUstadh(ustadh: Ustadh) {
        _selectedUstadh.value = ustadh
        // If there's a lesson selected, we can bookmark the change in educator
        val lesson = _selectedLesson.value
        val course = _selectedCourse.value
        if (course != null && lesson != null) {
            updateBookmark(course.id, lesson.id, ustadh.name, playbackProgress.value)
        }
    }

    fun selectLesson(lesson: Lesson) {
        _selectedLesson.value = lesson
        playbackProgress.value = 0
        stopAudio()
        loadNote(lesson.courseId, lesson.id)

        // Automatically bookmark this lesson as current position in this course
        val ustadh = _selectedUstadh.value ?: return
        updateBookmark(lesson.courseId, lesson.id, ustadh.name, 0)
    }

    fun loadNote(courseId: Int, lessonId: Int) {
        viewModelScope.launch {
            val note = repository.getNote(courseId, lessonId).firstOrNull()
            activeNoteText.value = note?.content ?: ""
        }
    }

    fun saveActiveNote() {
        val course = _selectedCourse.value ?: return
        val lesson = _selectedLesson.value ?: return
        val text = activeNoteText.value
        viewModelScope.launch {
            _isSavingNote.value = true
            if (text.trim().isEmpty()) {
                repository.deleteNote(course.id, lesson.id)
            } else {
                repository.saveNote(
                    UserNote(
                        courseId = course.id,
                        lessonId = lesson.id,
                        content = text
                    )
                )
            }
            delay(300) // Visual confirmation effect
            _isSavingNote.value = false
        }
    }

    private fun updateBookmark(courseId: Int, lessonId: Int, ustadhName: String, position: Int) {
        viewModelScope.launch {
            repository.saveBookmark(
                LessonBookmark(
                    courseId = courseId,
                    lessonId = lessonId,
                    ustadhName = ustadhName,
                    audioPosition = position,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    // --- Audio Control Engine (Simulated Logic) ---
    fun togglePlayPause() {
        val lesson = _selectedLesson.value ?: return
        if (isPlaying.value) {
            stopAudio()
        } else {
            isPlaying.value = true
            playbackJob = viewModelScope.launch {
                while (playbackProgress.value < lesson.durationSeconds) {
                    delay(1000)
                    playbackProgress.value += 1
                    
                    // Periodic update to bookmark position
                    if (playbackProgress.value % 5 == 0) {
                        val currentUs = _selectedUstadh.value?.name ?: "Unknown"
                        updateBookmark(lesson.courseId, lesson.id, currentUs, playbackProgress.value)
                    }
                }
                // Lesson complete! Automatically mark lesson progress as completed
                markActiveLessonCompleted()
                stopAudio()
            }
        }
    }

    fun stopAudio() {
        isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }

    fun seekAudio(toSeconds: Float) {
        val lesson = _selectedLesson.value ?: return
        playbackProgress.value = toSeconds.toInt().coerceIn(0, lesson.durationSeconds)
        val currentUs = _selectedUstadh.value?.name ?: "Unknown"
        updateBookmark(lesson.courseId, lesson.id, currentUs, playbackProgress.value)
    }

    // --- Lesson Progress Persistence ---
    fun markActiveLessonCompleted() {
        val course = _selectedCourse.value ?: return
        val lesson = _selectedLesson.value ?: return
        viewModelScope.launch {
            repository.markLessonCompleted(course.id, lesson.id)
        }
    }

    fun toggleLessonCompletion(courseId: Int, lessonId: Int, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            if (currentlyCompleted) {
                repository.unmarkLessonCompleted(courseId, lessonId)
            } else {
                repository.markLessonCompleted(courseId, lessonId)
            }
        }
    }

    // --- Devotional Dhikr Tracker Business ---
    fun incrementDhikr(name: String) {
        viewModelScope.launch {
            val counts = repository.allDhikrCounts.first()
            val oldObj = counts.firstOrNull { it.dhikrName == name }
            if (oldObj != null) {
                repository.saveDhikrCount(oldObj.copy(count = oldObj.count + 1))
            }
        }
    }

    fun resetDhikr(name: String) {
        viewModelScope.launch {
            val counts = repository.allDhikrCounts.first()
            val oldObj = counts.firstOrNull { it.dhikrName == name }
            if (oldObj != null) {
                repository.saveDhikrCount(oldObj.copy(count = 0))
            }
        }
    }

    // --- Quick Bookmarked Resumption from Dashboard ---
    fun resumeBookmark(bookmark: LessonBookmark) {
        val course = IslamicCourseProvider.allCourses.firstOrNull { it.id == bookmark.courseId } ?: return
        _selectedCourse.value = course
        val ustadh = course.teachers.firstOrNull { it.name == bookmark.ustadhName } ?: course.teachers.firstOrNull()
        _selectedUstadh.value = ustadh
        val lessons = IslamicCourseProvider.getLessonsForCourse(course.id, ustadh?.name ?: "Unknown")
        val lesson = lessons.firstOrNull { it.id == bookmark.lessonId }
        _selectedLesson.value = lesson
        playbackProgress.value = bookmark.audioPosition
        currentTab.value = 1 // Switch tab to Courses focus
        loadNote(course.id, bookmark.lessonId)
    }

    // --- Date Simulator for Testing fast triggers (Monday, Jummuah, White days, etc.) ---
    fun simulateDaysAhead(days: Int) {
        systemTimeMillis.value = System.currentTimeMillis() + days * 86400000L
    }

    fun resetSimulationTime() {
        systemTimeMillis.value = System.currentTimeMillis()
    }
}
