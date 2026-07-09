package com.app.dailytodo.domain.repository

import com.app.dailytodo.domain.model.UserModel
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.flow.Flow

interface UsersRepository {
    suspend fun getUser(userId: String): UserModel?

    fun listenToUserListUpdates(userId: String): Flow<DocumentSnapshot?>

    suspend fun updateUser(user: UserModel)

    suspend fun addUser(userId: String, name: String, lists: MutableList<String>)

    suspend fun deleteUser(userId: String)
}