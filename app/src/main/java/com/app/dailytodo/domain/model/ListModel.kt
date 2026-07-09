package com.app.dailytodo.domain.model

data class ListModel(
    val id: String = "",
    val name: String = "",
    val timestamp: Long = 0,
    val priority: Int = 0,
    var note: String = "",
    val content: List<ItemModel> = listOf(),
    val ownerId: String = ""
)