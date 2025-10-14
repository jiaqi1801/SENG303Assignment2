package nz.ac.canterbury.seng303.seng303_assignment_2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.FriendDao
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.util.Converter

@Database(entities = [User::class, Friend::class], version = 11)
@TypeConverters(Converter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun friendDao(): FriendDao

    companion object {

        private var INSTANCE: AppDatabase? = null
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "database-name"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}