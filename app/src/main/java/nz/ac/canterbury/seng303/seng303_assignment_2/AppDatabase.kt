package nz.ac.canterbury.seng303.seng303_assignment_2

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import nz.ac.canterbury.seng303.seng303_assignment_2.dao.UserDao
import nz.ac.canterbury.seng303.seng303_assignment_2.models.User
import nz.ac.canterbury.seng303.seng303_assignment_2.utils.generateHash
import java.util.concurrent.Executors

@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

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
                                val defaultPasswords = listOf(
                                    generateHash("default"),
                                    generateHash("default"),
                                    generateHash("default")
                                ) // generate three password hashes with the same salt.
                                getInstance(context).userDao().insertAll(
                                    User(1, "alice", "Alice", "Smith", defaultPasswords[0].hashedPassword, defaultPasswords[0].salt),
                                    User(2, "bob","Bob", "Johnson", defaultPasswords[1].hashedPassword, defaultPasswords[1].salt),
                                    User(3, "charlie","Charlie", "Lee", defaultPasswords[2].hashedPassword, defaultPasswords[2].salt)
                                )
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}