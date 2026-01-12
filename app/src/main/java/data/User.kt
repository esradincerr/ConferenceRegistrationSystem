package com.example.conferenceregistrationsystem.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: Int,
    val name: String,
    val title: String,
    val type: Int,
    val photoPath: String?
)
