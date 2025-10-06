package nz.ac.canterbury.seng303.seng303_assignment_2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.FriendDao
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.Friend
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import java.util.concurrent.Executors

@Database(entities = [User::class, Friend::class], version = 2)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun friendDao(): FriendDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS Friend (
                        user_id INTEGER NOT NULL,
                        friend_id INTEGER NOT NULL,
                        PRIMARY KEY(user_id, friend_id)
                    )
                """.trimIndent())
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "database-name"
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // run on background thread
                            Executors.newSingleThreadExecutor().execute {
                                val userDao = getInstance(context).userDao()
                                userDao.insertAll(
                                    User(1, "Alice", "Smith"),
                                    User(2, "Bob", "Johnson"),
                                    User(3, "Charlie", "Lee")
                                )
                            }
                        }
                    })
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}