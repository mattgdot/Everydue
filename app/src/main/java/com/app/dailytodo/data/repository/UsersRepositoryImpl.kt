package com.app.dailytodo.data.repository

import com.app.dailytodo.domain.model.UserModel
import com.app.dailytodo.domain.repository.UsersRepository
import com.google.firebase.firestore.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class UsersRepositoryImpl @Inject constructor(
    @Named("users_ref")
    private val usersRef: CollectionReference
) : UsersRepository {

    override suspend fun getUser(userId: String): UserModel? {
        return try {
            val documentSnapshot = usersRef.document(userId).get().await()
            if (documentSnapshot.exists()) {
                documentSnapshot.toObject(UserModel::class.java)
            } else {
                null
            }
        } catch (exception: Exception) {
            null
        }
    }

    override fun listenToUserListUpdates(userId: String): Flow<DocumentSnapshot?> = callbackFlow {
        val subscription = usersRef.document(userId).addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            if (snapshot != null && snapshot.exists()) {
                trySend(snapshot)
            } else {
                trySend(null)
            }
        }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateUser(user: UserModel) {
        usersRef.document(user.id).set(user, SetOptions.merge())
    }

    override suspend fun addUser(userId: String, name: String, lists: MutableList<String>) {
        val user = UserModel(
            id = userId, name = name, lists = lists
        )
        usersRef.document(userId).set(user)
    }

    override suspend fun deleteUser(userId: String) {
        try {
            usersRef.document(userId).delete()
        } catch (_: Exception) {
        }
    }
}