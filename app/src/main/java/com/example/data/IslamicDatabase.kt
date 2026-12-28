package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_notes")
data class UserNote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val courseId: Int,
    val lessonId: Int,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_bookmarks")
data class LessonBookmark(
    @PrimaryKey val courseId: Int,
    val lessonId: Int,
    val ustadhName: String,
    val audioPosition: Int = 0, // in seconds
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "lesson_progress", primaryKeys = ["courseId", "lessonId"])
data class LessonProgress(
    val courseId: Int,
    val lessonId: Int,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dhikr_counter")
data class DhikrCount(
    @PrimaryKey val dhikrName: String, // e.g., "SubhanAllah", "Alhamdulillah", "Allahu Akbar"
    val count: Int,
    val dailyGoal: Int = 100
)

@Dao
interface IslamicDao {
    // Notes
    @Query("SELECT * FROM user_notes WHERE courseId = :courseId AND lessonId = :lessonId LIMIT 1")
    fun getNote(courseId: Int, lessonId: Int): Flow<UserNote?>

    @Query("SELECT * FROM user_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<UserNote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: UserNote)

    @Query("DELETE FROM user_notes WHERE courseId = :courseId AND lessonId = :lessonId")
    suspend fun deleteNote(courseId: Int, lessonId: Int)

    // Bookmarks
    @Query("SELECT * FROM lesson_bookmarks ORDER BY timestamp DESC")
    fun getAllBookmarks(): Flow<List<LessonBookmark>>

    @Query("SELECT * FROM lesson_bookmarks WHERE courseId = :courseId LIMIT 1")
    fun getBookmarkForCourse(courseId: Int): Flow<LessonBookmark?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBookmark(bookmark: LessonBookmark)

    @Query("DELETE FROM lesson_bookmarks WHERE courseId = :courseId")
    suspend fun clearBookmark(courseId: Int)

    // Progress
    @Query("SELECT * FROM lesson_progress WHERE courseId = :courseId")
    fun getProgressForCourse(courseId: Int): Flow<List<LessonProgress>>

    @Query("SELECT * FROM lesson_progress")
    fun getAllProgress(): Flow<List<LessonProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markLessonCompleted(progress: LessonProgress)

    @Query("DELETE FROM lesson_progress WHERE courseId = :courseId AND lessonId = :lessonId")
    suspend fun unmarkLessonCompleted(courseId: Int, lessonId: Int)

    // Dhikr Counter
    @Query("SELECT * FROM dhikr_counter")
    fun getAllDhikrCounts(): Flow<List<DhikrCount>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDhikrCount(dhikrCount: DhikrCount)
}

@Database(
    entities = [UserNote::class, LessonBookmark::class, LessonProgress::class, DhikrCount::class],
    version = 1,
    exportSchema = false
)
abstract class IslamicDatabase : RoomDatabase() {
    abstract fun dao(): IslamicDao
}
