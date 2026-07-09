package com.app.dailytodo.presentation.todo

import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.dailytodo.domain.model.ItemModel
import com.app.dailytodo.domain.model.ListModel
import com.app.dailytodo.domain.repository.ListsRepository
import com.app.dailytodo.domain.repository.SharedPreferencesRepository
import com.app.dailytodo.domain.repository.UsersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TodoListViewModel @Inject constructor(
    private val usersRepository: UsersRepository,
    private val listsRepository: ListsRepository,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val application: Application
) : ViewModel() {

    private val _themeMode = MutableStateFlow(sharedPreferencesRepository.getThemeMode())
    val themeMode: StateFlow<Int> = _themeMode.asStateFlow()

    fun setThemeMode(mode: Int) {
        sharedPreferencesRepository.setThemeMode(mode)
        _themeMode.value = mode
    }

    private val _voiceLocale = MutableStateFlow(sharedPreferencesRepository.getVoiceLocale())
    val voiceLocale: StateFlow<String> = _voiceLocale.asStateFlow()

    fun setVoiceLocale(locale: String) {
        sharedPreferencesRepository.setVoiceLocale(locale)
        _voiceLocale.value = locale
    }

    private val _lists = MutableStateFlow<List<ListModel>>(emptyList())
    val lists: StateFlow<List<ListModel>> = _lists.asStateFlow()

    private val _currentList = MutableStateFlow<ListModel?>(null)
    val currentList: StateFlow<ListModel?> = _currentList.asStateFlow()

    private val _isListsLoading = MutableStateFlow(true)
    val isListsLoading: StateFlow<Boolean> = _isListsLoading.asStateFlow()

    private val _isItemsLoading = MutableStateFlow(false)
    val isItemsLoading: StateFlow<Boolean> = _isItemsLoading.asStateFlow()

    private val _newListIdEvent = MutableSharedFlow<String>()
    val newListIdEvent: SharedFlow<String> = _newListIdEvent.asSharedFlow()

    val userId: String = sharedPreferencesRepository.getUserId()
        .takeUnless { it.isNullOrBlank() }
        ?: run {
            val newId = UUID.randomUUID().toString()
            sharedPreferencesRepository.setUserId(newId)
            newId
        }

    init {
        loadUserLists()
    }

    private fun loadUserLists() {
        viewModelScope.launch {
            println("userid $userId")
            val user = usersRepository.getUser(userId)
            if (user == null) {
                usersRepository.addUser(userId, "User", mutableListOf())
            }

            usersRepository.listenToUserListUpdates(userId).collectLatest { snapshot ->
                val listIds = snapshot?.get("lists") as? List<String> ?: emptyList()
                if (listIds.isNotEmpty()) {
                    listsRepository.listenToListChanges(listIds).collectLatest { updatedLists ->
                        _lists.value = updatedLists ?: emptyList()
                        _isListsLoading.value = false
                    }
                } else {
                    _lists.value = emptyList()
                    _isListsLoading.value = false
                }
            }
        }
    }

    fun selectList(listId: String) {
        _isItemsLoading.value = true
        viewModelScope.launch {
            listsRepository.listenToItemsChanges(listId).collectLatest { list ->
                _currentList.value = list
                _isItemsLoading.value = false
            }
        }
    }

    fun addList(name: String) {
        viewModelScope.launch {
            val listId = listsRepository.addList(name, 0, emptyList(), userId)
            val user = usersRepository.getUser(userId)
            user?.let {
                val updatedLists = it.lists.toMutableList()
                updatedLists.add(0,listId)
                //updatedLists.add(listId)
                usersRepository.updateUser(it.copy(lists = updatedLists))
            }
            _newListIdEvent.emit(listId)
        }
    }

    fun renameList(listId: String, newName: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                listsRepository.updateList(it.copy(name = newName))
            }
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            if (list?.ownerId == userId) {
                // Owner deletes the actual data
                listsRepository.deleteList(listId)
            }

            // Everyone (owner or contributor) removes it from their account
            val user = usersRepository.getUser(userId)
            user?.let {
                val updatedLists = it.lists.toMutableList()
                updatedLists.remove(listId)
                usersRepository.updateUser(it.copy(lists = updatedLists))
            }
        }
    }

    fun addItem(listId: String, itemName: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.toMutableList()
                updatedItems.add(0, ItemModel(id = UUID.randomUUID().toString(), name = itemName))
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun toggleItem(listId: String, item: ItemModel) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.map { i ->
                    if (i.id == item.id) i.copy(checked = !i.checked) else i
                }.sortedBy { it.checked }

                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun renameItem(listId: String, itemId: String, newName: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.map { i ->
                    if (i.id == itemId) i.copy(name = newName) else i
                }
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun deleteItem(listId: String, itemId: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.filter { i -> i.id != itemId }
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun deleteCheckedItems(listId: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.filter { !it.checked }
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun deleteAllItems(listId: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                listsRepository.updateList(it.copy(content = emptyList()))
            }
        }
    }

    fun sortItemsAlphabetically(listId: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val sortedItems = it.content.sortedWith(
                    compareBy<ItemModel> { it.checked }.thenBy { it.name }
                )
                listsRepository.updateList(it.copy(content = sortedItems))
            }
        }
    }

    fun moveItem(listId: String, fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.toMutableList()
                if (fromIndex in updatedItems.indices && toIndex in updatedItems.indices) {
                    val item = updatedItems.removeAt(fromIndex)
                    updatedItems.add(toIndex, item)
                    listsRepository.updateList(it.copy(content = updatedItems))
                }
            }
        }
    }

    fun moveList(fromIndex: Int, toIndex: Int) {
        viewModelScope.launch {
            val user = usersRepository.getUser(userId)
            user?.let {
                var updatedLists = it.lists.toMutableList()
                if (fromIndex in updatedLists.indices && toIndex in updatedLists.indices) {
                    updatedLists = updatedLists.toMutableList().apply {
                        add(toIndex, removeAt(fromIndex))
                    }
//
//                    val listId = updatedLists.removeAt(fromIndex)
//                    updatedLists.add(toIndex, listId)
                    usersRepository.updateUser(it.copy(lists = updatedLists))
                }
            }
        }
    }

    fun sortListsAlphabetically() {
        viewModelScope.launch {
            val user = usersRepository.getUser(userId)
            val currentLists = _lists.value
            user?.let {
                val sortedListIds = it.lists.sortedBy { id ->
                    currentLists.find { list -> list.id == id }?.name ?: ""
                }
                usersRepository.updateUser(it.copy(lists = sortedListIds.toMutableList()))
            }
        }
    }

    fun checkAllItems(listId: String, checked: Boolean) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.map { i -> i.copy(checked = checked) }
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun updateListNote(listId: String, note: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                listsRepository.updateList(it.copy(note = note))
            }
        }
    }

    fun updateItemNote(listId: String, itemId: String, note: String) {
        viewModelScope.launch {
            val list = listsRepository.getList(listId)
            list?.let {
                val updatedItems = it.content.map { i ->
                    if (i.id == itemId) i.copy(note = note) else i
                }
                listsRepository.updateList(it.copy(content = updatedItems))
            }
        }
    }

    fun addSharedList(listId: String?) {
        if (listId != null) {
            viewModelScope.launch {
                val user = usersRepository.getUser(userId)
                user?.let {
                    val list = listsRepository.getList(listId)
                    if(list != null) {
                        if (!it.lists.contains(listId)) {
                            val updatedLists = it.lists.toMutableList()
                            updatedLists.add(listId)
                            usersRepository.updateUser(it.copy(lists = updatedLists))
                        } else {
                            Toast.makeText(application, "List already added", Toast.LENGTH_SHORT)
                                .show()
                        }
                    } else {
                        Toast.makeText(application, "Invalid list", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(application, "Invalid list", Toast.LENGTH_SHORT).show()
        }
    }

    fun deleteAllLists() {
        viewModelScope.launch {
            val currentLists = _lists.value
            currentLists.forEach { list ->
                if (list.ownerId == userId) {
                    listsRepository.deleteList(list.id)
                }
            }

            val user = usersRepository.getUser(userId)
            user?.let {
                usersRepository.updateUser(it.copy(lists = mutableListOf()))
            }
        }
    }
}
