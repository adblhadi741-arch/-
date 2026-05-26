package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "saved_avatars")
data class SavedAvatarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val avatarJson: String,
    val lastUpdated: Long
)

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val arabicText: String,
    val durationSeconds: Int,
    val avatarJson: String,
    val backgroundMusicName: String,
    val timestamp: Long
)

@Dao
interface AppDao {
    @Query("SELECT * FROM saved_avatars ORDER BY lastUpdated DESC")
    fun getAllSavedAvatars(): Flow<List<SavedAvatarEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAvatar(avatar: SavedAvatarEntity): Long

    @Query("DELETE FROM saved_avatars WHERE id = :avatarId")
    fun deleteAvatar(avatarId: Long)

    @Query("SELECT * FROM video_projects ORDER BY timestamp DESC")
    fun getAllVideoProjects(): Flow<List<VideoProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertVideoProject(project: VideoProjectEntity): Long

    @Query("DELETE FROM video_projects WHERE id = :projectId")
    fun deleteVideoProject(projectId: Long)
}

@Database(entities = [SavedAvatarEntity::class, VideoProjectEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arabic_avatars_videos.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
