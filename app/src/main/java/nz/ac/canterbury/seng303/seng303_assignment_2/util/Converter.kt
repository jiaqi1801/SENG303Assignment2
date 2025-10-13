package nz.ac.canterbury.seng303.seng303_assignment_2.util

import androidx.room.TypeConverter
import com.google.gson.Gson
import nz.ac.canterbury.seng303.seng303_assignment_2.models.UserPreferences

class Converter {
    private val gson = Gson()

    @TypeConverter
    fun fromUserPreferences(userPreferences: UserPreferences): String {
        return gson.toJson(userPreferences)
    }

    @TypeConverter
    fun toUserPreferences(data: String): UserPreferences {
        return gson.fromJson(data, UserPreferences::class.java)
    }
}