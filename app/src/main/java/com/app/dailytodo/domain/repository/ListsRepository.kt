package com.app.dailytodo.domain.repository

import com.app.dailytodo.domain.model.ItemModel
import com.app.dailytodo.domain.model.ListModel
import kotlinx.coroutines.flow.Flow

interface ListsRepository {
    suspend fun getList(listId: String): ListModel?

    suspend fun addList(name: String, priority: Int, content: List<ItemModel>, ownerId: String): String

    fun listenToListChanges(listIds: List<String>): Flow<List<ListModel>?>
    fun listenToItemsChanges(listId: String): Flow<ListModel?>

    suspend fun updateList(list: ListModel)

    suspend fun deleteList(listId: String)
}