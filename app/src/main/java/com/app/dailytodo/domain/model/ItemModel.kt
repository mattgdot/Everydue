package com.app.dailytodo.domain.model

data class ItemModel(
    val id: String = "",
    var name: String = "",
    var note: String = "",
    var checked: Boolean = false,
    var timestamp: Long = System.currentTimeMillis()
)