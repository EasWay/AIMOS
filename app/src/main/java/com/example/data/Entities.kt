package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseKey: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val isCompleted: Boolean = false,
    val timeToComplete: String = "",
    val authorEmail: String = "",
    val lastUpdatedBy: String = ""
)

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseKey: String = "",
    val name: String = "",
    val category: String = "",
    val instructor: String = "",
    val progress: Float = 0f,
    val mastery: Int = 0,
    val consistencyScore: Int = 0,
    val analyticalScore: Int = 0,
    val logicalScore: Int = 0
)

@Entity(tableName = "classes")
data class AcademicClass(
     @PrimaryKey(autoGenerate = true) val id: Int = 0,
     val firebaseKey: String = "",
     val dayOfWeek: String = "", 
     val timeBlock: String = "",
     val name: String = "",
     val type: String = "",
     val details: String = ""
)

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseKey: String = "",
    val text: String = "",
    val course: String = "",
    val status: String = "Pending",
    val answer: String? = null,
    val imageUri: String? = null,
    val answerImageUri: String? = null,
    val authorEmail: String = "",
    val lastUpdatedBy: String = ""
)

@Entity(tableName = "reflections")
data class Reflection(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseKey: String = "",
    val date: String = "",
    val content: String = "",
    val mood: String = "",
    val authorEmail: String = ""
)

@Entity(tableName = "mentor_sessions")
data class MentorSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val firebaseKey: String = "",
    val nextSessionDate: String = "",
    val agenda: String = "",
    val feedback: String = "",
    val authorEmail: String = ""
)

@Dao
interface AimosDao {
    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<Task>>

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun getTaskCount(): Int

    @Insert
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<Course>>

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun getCourseCount(): Int
    
    @Insert
    suspend fun insertCourse(course: Course)

    @Query("SELECT * FROM classes WHERE dayOfWeek = :day")
    fun getClassesForDay(day: String): Flow<List<AcademicClass>>

    @Query("SELECT COUNT(*) FROM classes")
    suspend fun getClassCount(): Int

    @Query("SELECT * FROM classes")
    fun getAllClasses(): Flow<List<AcademicClass>>

    @Insert
    suspend fun insertClasses(classes: List<AcademicClass>)
    
    @Query("SELECT * FROM questions ORDER BY id DESC")
    fun getAllQuestions(): Flow<List<Question>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Insert
    suspend fun insertQuestion(question: Question)

    @Update
    suspend fun updateQuestion(question: Question)

    @Query("SELECT * FROM reflections ORDER BY id DESC")
    fun getAllReflections(): Flow<List<Reflection>>

    @Insert
    suspend fun insertReflection(reflection: Reflection)
    
    @Query("SELECT * FROM mentor_sessions ORDER BY id DESC LIMIT 1")
    fun getLatestSession(): Flow<MentorSession?>

    @Insert
    suspend fun insertMentorSession(session: MentorSession)
}
