package com.app.dailytodo.data.repository

import com.app.dailytodo.domain.model.ItemModel
import com.app.dailytodo.domain.model.ListModel
import com.app.dailytodo.domain.repository.ListsRepository
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class ListsRepositoryImpl @Inject constructor(
    @Named("lists_ref")
    private val listsRef: CollectionReference
) : ListsRepository {

    override suspend fun getList(listId: String): ListModel? {
        return try {
            val documentSnapshot = listsRef.document(listId).get().await()
            if (documentSnapshot.exists()) {
                documentSnapshot.toObject(ListModel::class.java)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun addList(name: String, priority: Int, content: List<ItemModel>, ownerId: String): String {
        val id = listsRef.document().id
        val list = ListModel(
            id = id,
            name = name,
            priority = priority,
            content = content,
            timestamp = System.currentTimeMillis(),
            ownerId = ownerId
        )
        listsRef.document(id).set(list)
        return id
    }

    override fun listenToListChanges(listIds: List<String>): Flow<List<ListModel>?> = callbackFlow {
        if (listIds.isEmpty()) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val subscription = listsRef.whereIn("id", listIds)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                if (value != null) {
                    val lists = value.mapNotNull { it.toObject(ListModel::class.java) }
                    val orderById = listIds.withIndex().associate { it.value to it.index }
                    val sortedLists = lists.sortedBy { orderById[it.id] }
                    trySend(sortedLists)
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    override fun listenToItemsChanges(listId: String): Flow<ListModel?> = callbackFlow {
        val subscription = listsRef.document(listId)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                if (value != null && value.exists()) {
                    trySend(value.toObject(ListModel::class.java))
                } else {
                    trySend(null)
                }
            }
        awaitClose { subscription.remove() }
    }

    override suspend fun updateList(list: ListModel) {
        listsRef.document(list.id).set(list, SetOptions.merge())
    }

    override suspend fun deleteList(listId: String) {
        try {
            listsRef.document(listId).delete().await()
        } catch (_: Exception) {
        }
    }
}