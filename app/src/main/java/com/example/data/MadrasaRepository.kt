package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MadrasaRepository(private val context: Context) {

    private val db: MadrasaDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            MadrasaDatabase::class.java,
            "madrasa_database"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val dao: MadrasaDao by lazy { db.madrasaDao() }

    // Live Flow Stream getters
    fun getAllStudents(): Flow<List<Student>> = dao.getAllStudents()
    fun searchStudents(query: String): Flow<List<Student>> = dao.searchStudents(query)
    fun getAttendanceForDate(date: String): Flow<List<Attendance>> = dao.getAttendanceForDate(date)
    fun getAttendanceForStudent(studentId: String): Flow<List<Attendance>> = dao.getAttendanceForStudent(studentId)
    fun getLessonsForStudent(studentId: String): Flow<List<LessonReport>> = dao.getLessonsForStudent(studentId)
    fun getLatestLessonForStudent(studentId: String): Flow<LessonReport?> = dao.getLatestLessonForStudent(studentId)
    fun getNamazForStudent(studentId: String): Flow<List<NamazRecord>> = dao.getNamazForStudent(studentId)
    fun getLatestNamazForStudent(studentId: String): Flow<NamazRecord?> = dao.getLatestNamazForStudent(studentId)
    fun getAllFinance(): Flow<List<Finance>> = dao.getAllFinance()

    // Suspend operational methods
    suspend fun getStudentById(id: String): Student? = withContext(Dispatchers.IO) {
        dao.getStudentById(id)
    }

    suspend fun insertStudent(student: Student) = withContext(Dispatchers.IO) {
        dao.insertStudent(student)
    }

    suspend fun deleteStudentById(studentId: String) = withContext(Dispatchers.IO) {
        dao.deleteStudentById(studentId)
    }

    suspend fun insertAttendance(attendance: Attendance) = withContext(Dispatchers.IO) {
        dao.insertAttendance(attendance)
    }

    suspend fun insertAttendances(attendances: List<Attendance>) = withContext(Dispatchers.IO) {
        dao.insertAttendances(attendances)
    }

    suspend fun deleteAttendance(studentId: String, date: String) = withContext(Dispatchers.IO) {
        dao.deleteAttendance(studentId, date)
    }

    suspend fun insertLessonReport(report: LessonReport) = withContext(Dispatchers.IO) {
        dao.insertLessonReport(report)
    }

    suspend fun insertNamazRecord(record: NamazRecord) = withContext(Dispatchers.IO) {
        dao.insertNamazRecord(record)
    }

    suspend fun insertFinance(finance: Finance) = withContext(Dispatchers.IO) {
        dao.insertFinance(finance)
    }

    suspend fun deleteFinanceById(id: Int) = withContext(Dispatchers.IO) {
        dao.deleteFinanceById(id)
    }

    // Seed Data if Database is empty
    fun preseedDatabaseIfEmpty(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            // Check if student list is empty
            val studentCount = db.openHelper.readableDatabase.compileStatement("SELECT COUNT(*) FROM students").simpleQueryForLong()
            if (studentCount == 0L) {
                // Seed Students
                val sampleStudents = listOf(
                    Student(
                        id = "S-1001",
                        name = "Muhammad Ahmed",
                        fatherName = "Abdul Rasheed",
                        caste = "Rizvi",
                        age = 15,
                        address = "Chak 109 GB, Jaranwala, Faisalabad",
                        phoneNumber = "0300-1234567",
                        gmail = "ahmed.rizvi@gmail.com",
                        admissionDate = "2026-01-10",
                        admissionReference = "Maulana Rizwan"
                    ),
                    Student(
                        id = "S-1002",
                        name = "Bilal Naqshbandi",
                        fatherName = "Zahid Hussain",
                        caste = "Bhatti",
                        age = 14,
                        address = "Jaranwala Road, Faisalabad",
                        phoneNumber = "0321-7654321",
                        gmail = "bilal.naqsh@gmail.com",
                        admissionDate = "2026-02-15",
                        admissionReference = "Self"
                    ),
                    Student(
                        id = "S-1003",
                        name = "Zain Barkati",
                        fatherName = "Muhammad Shafi",
                        caste = "Ansari",
                        age = 16,
                        address = "Jinnah Colony, Faisalabad",
                        phoneNumber = "0333-9876543",
                        gmail = "zain.barkat@gmail.com",
                        admissionDate = "2026-03-01",
                        admissionReference = "Pir Shafi Sahib"
                    )
                )
                for (s in sampleStudents) {
                    dao.insertStudent(s)
                }

                // Seed Attendance (for past 3 days)
                val dates = listOf("2026-06-02", "2026-06-03", "2026-06-04")
                for (d in dates) {
                    dao.insertAttendance(Attendance(studentId = "S-1001", date = d, status = "Present"))
                    dao.insertAttendance(Attendance(studentId = "S-1002", date = d, status = "Present"))
                    dao.insertAttendance(Attendance(studentId = "S-1003", date = d, status = if (d == "2026-06-03") "Absent" else "Present"))
                }

                // Seed Lesson Reports
                dates.forEachIndexed { index, d ->
                    dao.insertLessonReport(LessonReport(
                        studentId = "S-1001",
                        date = d,
                        sabaq = "Surah Al-Baqarah Ayah ${10 + index * 5} to ${15 + index * 5}",
                        sabqi = "Surah Al-Baqarah Ayah 1 to 9",
                        manzil = "Para 1 Section ${index + 1}",
                        duain = "Dua-e-Qunoot & Safar ki Dua"
                    ))
                    dao.insertLessonReport(LessonReport(
                        studentId = "S-1002",
                        date = d,
                        sabaq = "Surah Ali 'Imran Ayah ${20 + index * 3}",
                        sabqi = "Surah Al-Baqarah Last Section",
                        manzil = "Para 2 Complete",
                        duain = "Subah o Sham ki Duain"
                    ))
                    dao.insertLessonReport(LessonReport(
                        studentId = "S-1003",
                        date = d,
                        sabaq = "Para 30 Surah Naba",
                        sabqi = "Surah Nazi'at",
                        manzil = "Para 29 Last Quarter",
                        duain = "Ghar dakhil hone ki dua"
                    ))
                }

                // Seed Namaz Records
                for (d in dates) {
                    dao.insertNamazRecord(NamazRecord(
                        studentId = "S-1001", date = d,
                        fajr = true, zuhr = true, asr = true, maghrib = true, isha = true
                    ))
                    dao.insertNamazRecord(NamazRecord(
                        studentId = "S-1002", date = d,
                        fajr = true, zuhr = true, asr = false, maghrib = true, isha = true
                    ))
                    dao.insertNamazRecord(NamazRecord(
                        studentId = "S-1003", date = d,
                        fajr = false, zuhr = true, asr = true, maghrib = false, isha = true
                    ))
                }

                // Seed Finance Data
                val finances = listOf(
                    Finance(type = "Income", category = "Donation", donorOrDescription = "Haji Muhammad Saleem", amount = 15000.0, date = "2026-06-01", remarks = "For Madrasa expansion"),
                    Finance(type = "Income", category = "Zakat", donorOrDescription = "Chaudhary Nabeel", amount = 25000.0, date = "2026-06-02", remarks = "Sadaqah/Zakat Fund"),
                    Finance(type = "Income", category = "General", donorOrDescription = "Monthly Subscription", amount = 8500.0, date = "2026-06-03", remarks = "Collected from local community"),
                    Finance(type = "Expense", category = "Salary", donorOrDescription = "Staff Salaries", amount = 12000.0, date = "2026-06-03", remarks = "Paid Qari Rizwan salary"),
                    Finance(type = "Expense", category = "Utility", donorOrDescription = "Electricity Bill", amount = 4500.0, date = "2026-06-03", remarks = "May 2026 bill payment"),
                    Finance(type = "Expense", category = "Food", donorOrDescription = "Student Langar / Meals", amount = 6000.0, date = "2026-06-04", remarks = "Daily ration purchase")
                )
                for (f in finances) {
                    dao.insertFinance(f)
                }
            }
        }
    }
}
