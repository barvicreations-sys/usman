package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// 1. Entities
@Entity(tableName = "students")
data class Student(
    @PrimaryKey val id: String, // e.g. "S-1001"
    val name: String,
    val fatherName: String,
    val caste: String,
    val age: Int,
    val address: String,
    val phoneNumber: String,
    val gmail: String,
    val admissionDate: String,
    val admissionReference: String
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val date: String, // YYYY-MM-DD
    val status: String // "Present" or "Absent"
)

@Entity(tableName = "lessons")
data class LessonReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val date: String, // YYYY-MM-DD
    val sabaq: String,
    val sabqi: String,
    val manzil: String,
    val duain: String
)

@Entity(tableName = "namaz_records")
data class NamazRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val date: String, // YYYY-MM-DD
    val fajr: Boolean,
    val zuhr: Boolean,
    val asr: Boolean,
    val maghrib: Boolean,
    val isha: Boolean
)

@Entity(tableName = "finance")
data class Finance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Income" or "Expense"
    val category: String, // e.g. "Donation", "Zakat", "Salary", "Utility"
    val donorOrDescription: String,
    val amount: Double,
    val date: String, // YYYY-MM-DD
    val remarks: String
)

// 2. DAOs
@Dao
interface MadrasaDao {
    // Student Queries
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: String): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Update
    suspend fun updateStudent(student: Student)

    @Query("DELETE FROM students WHERE id = :studentId")
    suspend fun deleteStudentById(studentId: String)

    @Query("SELECT * FROM students WHERE name LIKE '%' || :query || '%' OR id LIKE '%' || :query || '%' OR fatherName LIKE '%' || :query || '%'")
    fun searchStudents(query: String): Flow<List<Student>>

    // Attendance Queries
    @Query("SELECT * FROM attendance WHERE date = :date")
    fun getAttendanceForDate(date: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId ORDER BY date DESC")
    fun getAttendanceForStudent(studentId: String): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendances(attendances: List<Attendance>)

    @Query("DELETE FROM attendance WHERE studentId = :studentId AND date = :date")
    suspend fun deleteAttendance(studentId: String, date: String)

    // Lesson Queries
    @Query("SELECT * FROM lessons WHERE studentId = :studentId ORDER BY date DESC")
    fun getLessonsForStudent(studentId: String): Flow<List<LessonReport>>

    @Query("SELECT * FROM lessons WHERE studentId = :studentId ORDER BY date DESC LIMIT 1")
    fun getLatestLessonForStudent(studentId: String): Flow<LessonReport?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessonReport(report: LessonReport)

    // Namaz Queries
    @Query("SELECT * FROM namaz_records WHERE studentId = :studentId ORDER BY date DESC")
    fun getNamazForStudent(studentId: String): Flow<List<NamazRecord>>

    @Query("SELECT * FROM namaz_records WHERE studentId = :studentId ORDER BY date DESC LIMIT 1")
    fun getLatestNamazForStudent(studentId: String): Flow<NamazRecord?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNamazRecord(record: NamazRecord)

    // Finance Queries
    @Query("SELECT * FROM finance ORDER BY date DESC")
    fun getAllFinance(): Flow<List<Finance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFinance(finance: Finance)

    @Query("DELETE FROM finance WHERE id = :id")
    suspend fun deleteFinanceById(id: Int)
}

// 3. Room Database
@Database(
    entities = [Student::class, Attendance::class, LessonReport::class, NamazRecord::class, Finance::class],
    version = 1,
    exportSchema = false
)
abstract class MadrasaDatabase : RoomDatabase() {
    abstract fun madrasaDao(): MadrasaDao
}
