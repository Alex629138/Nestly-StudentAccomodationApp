package com.example.studentaccomodationapp.data

import kotlinx.coroutines.flow.Flow

class MessageRepository(private val messageDao: MessageDao) {

    fun getMessagesForUser(email: String): Flow<List<Message>> {
        return messageDao.getMessagesForUser(email)
    }

    fun getMessagesForAccommodation(accommodationId: Int, userEmail: String): Flow<List<Message>> {
        return messageDao.getMessagesForAccommodation(accommodationId, userEmail)
    }

    fun getMessagesForAccommodationAll(accommodationId: Int): Flow<List<Message>> {
        return messageDao.getMessagesForAccommodationAll(accommodationId)
    }

    fun getUnreadSenders(email: String): Flow<List<String>> {
        return messageDao.getUnreadSenders(email)
    }

    suspend fun sendMessage(message: Message) {
        messageDao.insertMessage(message)
    }

    suspend fun markAsRead(email: String, senderEmail: String) {
        messageDao.markAsRead(email, senderEmail)
    }
}