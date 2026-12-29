package br.com.planoconcursos.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class Score(val hits: Int, val misses: Int, val total: Int = hits + misses)

@Entity(tableName = "sessions")
data class Session(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val examName: String,
    val mode: String, // "MULTIPLE" ou "TRUE_FALSE"
    val startMillis: Long,
    val endMillis: Long,
    val durationSec: Long,
    @Embedded(prefix = "spec_") val specific: Score,
    @Embedded(prefix = "math_") val math: Score,
    @Embedded(prefix = "port_") val portuguese: Score,
)

@Dao
interface SessionDao {
    @Insert suspend fun insert(session: Session): Long
    @Query("SELECT * FROM sessions ORDER BY startMillis DESC") fun all(): Flow<List<Session>>
    @Query("SELECT * FROM sessions WHERE id = :id") suspend fun byId(id: Long): Session?
    @Query("SELECT * FROM sessions WHERE endMillis >= :from") suspend fun since(from: Long): List<Session>
    @Query("DELETE FROM sessions WHERE id = :id") suspend fun delete(id: Long)
}

@Database(entities = [Session::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessions(): SessionDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "plano.db")
                .build().also { instance = it }
        }
    }
}
