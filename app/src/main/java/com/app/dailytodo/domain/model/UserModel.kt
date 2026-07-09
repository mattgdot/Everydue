package com.app.dailytodo.domain.model

data class UserModel(
    val id: String = "",
    val name: String = "",
    val lists: MutableList<String> = mutableListOf()
)