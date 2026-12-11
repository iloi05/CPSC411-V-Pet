package com.example.cpsc411_project.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val email: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "current_user",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["email"],
            childColumns = ["email"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["email"])]
)
data class CurrentUserEntity(
    @PrimaryKey
    val id: Int = 1,
    val email: String,
    val loggedInAt: Long = System.currentTimeMillis()
)
