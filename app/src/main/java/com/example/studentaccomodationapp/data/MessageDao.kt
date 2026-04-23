package com.example.studentaccomodationapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE (senderEmail = :email OR receiverEmail = :email) ORDER BY timestamp ASC")
    fun getMessagesForUser(email: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE accommodationId = :accommodationId AND (senderEmail = :userEmail OR receiverEmail = :userEmail) ORDER BY timestamp ASC")
    fun getMessagesForAccommodation(accommodationId: Int, userEmail: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE accommodationId = :accommodationId ORDER BY timestamp ASC")
    fun getMessagesForAccommodationAll(accommodationId: Int): Flow<List<Message>>

    @Query("SELECT DISTINCT senderEmail FROM messages WHERE receiverEmail = :email AND isRead = 0")
    fun getUnreadSenders(email: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET isRead = 1 WHERE receiverEmail = :email AND senderEmail = :senderEmail")
    suspend fun markAsRead(email: String, senderEmail: String)
}