package uk.ac.tees.mad.s3648758.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase


@Database(
    entities = [
        UserProfileEntity::class,
        WatchlistEntity::class,
        WatchedEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CineQueueDatabase : RoomDatabase() {
    
    abstract fun userProfileDao(): UserProfileDao
    abstract fun watchlistDao(): WatchlistDao
    abstract fun watchedDao(): WatchedDao
    
    companion object {
        @Volatile
        private var INSTANCE: CineQueueDatabase? = null
        
        fun getInstance(context: Context): CineQueueDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CineQueueDatabase::class.java,
                    "cinequeue.db"
                ).build().also { INSTANCE =  it }
            }
        }
    }
}