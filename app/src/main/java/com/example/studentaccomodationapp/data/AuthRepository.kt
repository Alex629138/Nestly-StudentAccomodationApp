package com.example.studentaccomodationapp.data

import org.mindrot.jbcrypt.BCrypt

class AuthRepository(private val userDao: UserDao) {

    suspend fun signup(firstName: String, lastName: String, email: String, password: String, role: String): Result<Unit> {
        val existingUser = userDao.getUserByEmail(email)
        if (existingUser != null) {
            return Result.failure(Exception("User already exists"))
        }

        val passwordHash = BCrypt.hashpw(password, BCrypt.gensalt())
        val newUser = User(
            firstName = firstName,
            lastName = lastName,
            email = email, 
            passwordHash = passwordHash, 
            role = role
        )
        
        return try {
            userDao.insertUser(newUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        val user = userDao.getUserByEmail(email)
        if (user == null) {
            return Result.failure(Exception("Invalid email or password"))
        }

        return if (BCrypt.checkpw(password, user.passwordHash)) {
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid email or password"))
        }
    }
}
