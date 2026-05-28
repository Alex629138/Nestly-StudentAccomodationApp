package com.example.studentaccomodationapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Accommodation::class, User::class, Message::class, Reservation::class], version = 7, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accommodationDao(): AccommodationDao
    abstract fun userDao(): UserDao
    abstract fun messageDao(): MessageDao
    abstract fun reservationDao(): ReservationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_accomodation_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
