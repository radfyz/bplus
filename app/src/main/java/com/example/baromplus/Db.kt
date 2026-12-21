package com.example.baromplus

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Scores are hundredths (Int). "pos" keeps the order of every list.
@Entity(tableName = "sheets")
data class SheetRow(
    @PrimaryKey val pos: Int,
    val name: String,
    val maxQ: Int,
    // file names of the pictures taken of this sheet's paper, comma separated
    @ColumnInfo(defaultValue = "''") val photos: String = "",
    // the student's name for this paper
    @ColumnInfo(defaultValue = "''") val student: String = ""
)

@Entity(tableName = "entries", primaryKeys = ["sheetPos", "pos"])
data class EntryRow(val sheetPos: Int, val pos: Int, val value: Int)

// "entries" = the scores typed on the main screen for this paper, comma separated (empty for old rows).
@Entity(tableName = "memory")
data class MemRow(
    @PrimaryKey val pos: Int,
    val school: String,
    val cls: String,
    val exam: String,
    val score: Int,
    @ColumnInfo(defaultValue = "''") val entries: String = "",
    // file names of the pictures taken of this paper, comma separated
    @ColumnInfo(defaultValue = "''") val photos: String = "",
    @ColumnInfo(defaultValue = "''") val student: String = ""
)

@Entity(tableName = "saved_schools")
data class SchoolRow(@PrimaryKey val pos: Int, val name: String)

@Entity(tableName = "saved_classes")
data class ClassRow(@PrimaryKey val pos: Int, val school: String, val name: String)

@Entity(tableName = "saved_exams")
data class ExamRow(@PrimaryKey val pos: Int, val school: String, val cls: String, val name: String)

@Entity(tableName = "exam_dates")
data class ExamDateRow(@PrimaryKey val pos: Int, val school: String, val cls: String, val name: String, val date: String)

// One row (id 0): the current sheet, the keypad keys and the school / class / exam that is set now.
@Entity(tableName = "app_state")
data class StateRow(@PrimaryKey val id: Int, val cur: Int, val keys: String, val school: String, val cls: String, val exam: String)

@Dao
interface BaromDao {
    @Query("SELECT * FROM sheets ORDER BY pos") fun sheets(): List<SheetRow>
    @Query("SELECT * FROM entries ORDER BY sheetPos, pos") fun entries(): List<EntryRow>
    @Query("SELECT * FROM memory ORDER BY pos") fun memory(): List<MemRow>
    @Query("SELECT * FROM saved_schools ORDER BY pos") fun schools(): List<SchoolRow>
    @Query("SELECT * FROM saved_classes ORDER BY pos") fun classes(): List<ClassRow>
    @Query("SELECT * FROM saved_exams ORDER BY pos") fun exams(): List<ExamRow>
    @Query("SELECT * FROM exam_dates ORDER BY pos") fun examDates(): List<ExamDateRow>
    @Query("SELECT * FROM app_state WHERE id = 0") fun state(): StateRow?

    @Query("DELETE FROM sheets") fun clearSheets()
    @Query("DELETE FROM entries") fun clearEntries()
    @Query("DELETE FROM memory") fun clearMemory()
    @Query("DELETE FROM saved_schools") fun clearSchools()
    @Query("DELETE FROM saved_classes") fun clearClasses()
    @Query("DELETE FROM saved_exams") fun clearExams()
    @Query("DELETE FROM exam_dates") fun clearExamDates()
    @Query("DELETE FROM app_state") fun clearState()

    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putSheets(rows: List<SheetRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putEntries(rows: List<EntryRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putMemory(rows: List<MemRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putSchools(rows: List<SchoolRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putClasses(rows: List<ClassRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putExams(rows: List<ExamRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putExamDates(rows: List<ExamDateRow>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) fun putState(row: StateRow)
}

@Database(
    entities = [SheetRow::class, EntryRow::class, MemRow::class, SchoolRow::class, ClassRow::class,
        ExamRow::class, ExamDateRow::class, StateRow::class],
    version = 4,
    exportSchema = false
)
abstract class BaromDb : RoomDatabase() {
    abstract fun dao(): BaromDao

    companion object {
        @Volatile private var instance: BaromDb? = null

        // 1 -> 2: every saved paper also keeps the scores that were added up to its total.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE memory ADD COLUMN entries TEXT NOT NULL DEFAULT ''")
            }
        }

        // 2 -> 3: sheets and saved papers also keep the pictures taken of the paper.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sheets ADD COLUMN photos TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE memory ADD COLUMN photos TEXT NOT NULL DEFAULT ''")
            }
        }

        // 3 -> 4: sheets and saved papers also keep the student's name.
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sheets ADD COLUMN student TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE memory ADD COLUMN student TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(context: Context): BaromDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, BaromDb::class.java, "baromplus.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build().also { instance = it }
        }
    }
}
