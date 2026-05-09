package com.efficio.classflow.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "schedule_table")
data class ScheduleEntity(
    @PrimaryKey val id: Int,
    val dayOfWeek: String,
    val startTime: String,
    val endTime: String,
    val subjectCode: String,
    val subjectName: String,
    val location: String,
    val professorName: String,
    val hexColor: Long,
    val isBreak: Boolean = false
)

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedule_table WHERE dayOfWeek = :day ORDER BY id ASC")
    fun getScheduleForDay(day: String): Flow<List<ScheduleEntity>>
    @Query("SELECT * FROM schedule_table ORDER BY id ASC")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: List<ScheduleEntity>)
}

@Database(entities = [ScheduleEntity::class], version = 1, exportSchema = false)
abstract class ClassFlowDatabase : RoomDatabase() {
    abstract fun scheduleDao(): ScheduleDao
    companion object {
        @Volatile private var INSTANCE: ClassFlowDatabase? = null
        fun getDatabase(context: Context): ClassFlowDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(context.applicationContext, ClassFlowDatabase::class.java, "classflow_db").build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class ScheduleRepository(private val scheduleDao: ScheduleDao) {
    fun getTodaysSchedule(day: String) = scheduleDao.getScheduleForDay(day)
    fun getAllSchedules() = scheduleDao.getAllSchedules()

    suspend fun prefillDatabase() {
        val fullSchedule = listOf(
            // MON
            ScheduleEntity(1, "MONDAY", "09:00", "10:00", "BEEE", "Basic Electrical Eng.", "G101", "Ms. Reena Dhull", 0xFFD32F2F),
            ScheduleEntity(2, "MONDAY", "10:00", "11:00", "Math", "Mathematics", "G101", "Dr. Elam Siwach", 0xFF1976D2),
            ScheduleEntity(3, "MONDAY", "12:00", "01:00", "Chemistry", "Chemistry", "G101", "Dr. Harjot Kaur", 0xFFF57C00),
            // TUE
            ScheduleEntity(10, "TUESDAY", "09:00", "11:00", "Chem Lab", "Chemistry Lab G2", "LAB", "Dr. Harjot Kaur", 0xFFF57C00),
            // WED
            ScheduleEntity(15, "WEDNESDAY", "09:00", "10:00", "Math", "Mathematics", "G101", "Dr. Elam Siwach", 0xFF1976D2),
            ScheduleEntity(20, "WEDNESDAY", "02:00", "04:00", "Workshop Lab", "Mfg. Workshop G2", "LAB 2", "Dr. Milap Sharma", 0xFF7B1FA2),
            // THU
            ScheduleEntity(25, "THURSDAY", "09:00", "11:00", "Chem Lab G1", "Chemistry Lab G1", "LAB 1", "Dr. Harjot Kaur", 0xFFF57C00),
            // FRI
            ScheduleEntity(30, "FRIDAY", "10:00", "11:00", "Design Thinking", "Design Thinking (G1)", "G101", "Dr. Divya Garg", 0xFF7B1FA2)
        )
        scheduleDao.insertSchedule(fullSchedule)
    }
}