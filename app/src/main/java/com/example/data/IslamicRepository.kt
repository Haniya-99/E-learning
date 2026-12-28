package com.example.data

import kotlinx.coroutines.flow.Flow

class IslamicRepository(private val dao: IslamicDao) {

    fun getNote(courseId: Int, lessonId: Int): Flow<UserNote?> = dao.getNote(courseId, lessonId)

    val allNotes: Flow<List<UserNote>> = dao.getAllNotes()

    suspend fun saveNote(note: UserNote) = dao.saveNote(note)

    suspend fun deleteNote(courseId: Int, lessonId: Int) = dao.deleteNote(courseId, lessonId)

    val allBookmarks: Flow<List<LessonBookmark>> = dao.getAllBookmarks()

    fun getBookmarkForCourse(courseId: Int): Flow<LessonBookmark?> = dao.getBookmarkForCourse(courseId)

    suspend fun saveBookmark(bookmark: LessonBookmark) = dao.saveBookmark(bookmark)

    suspend fun clearBookmark(courseId: Int) = dao.clearBookmark(courseId)

    fun getProgressForCourse(courseId: Int): Flow<List<LessonProgress>> = dao.getProgressForCourse(courseId)

    val allProgress: Flow<List<LessonProgress>> = dao.getAllProgress()

    suspend fun markLessonCompleted(courseId: Int, lessonId: Int) {
        dao.markLessonCompleted(LessonProgress(courseId, lessonId))
    }

    suspend fun unmarkLessonCompleted(courseId: Int, lessonId: Int) {
        dao.unmarkLessonCompleted(courseId, lessonId)
    }

    val allDhikrCounts: Flow<List<DhikrCount>> = dao.getAllDhikrCounts()

    suspend fun saveDhikrCount(dhikrCount: DhikrCount) = dao.saveDhikrCount(dhikrCount)
}
