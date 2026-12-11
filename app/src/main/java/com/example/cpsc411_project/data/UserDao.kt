package com.example.cpsc411_project.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users ORDER BY createdAt ASC")
    fun observeAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setCurrentUser(currentUser: CurrentUserEntity)

    @Query("SELECT * FROM current_user WHERE id = 1 LIMIT 1")
    suspend fun getCurrentUserSession(): CurrentUserEntity?

    @Query(
        """
        SELECT users.* FROM users
        INNER JOIN current_user ON users.email = current_user.email
        WHERE current_user.id = 1
        LIMIT 1
        """
    )
    suspend fun getCurrentUser(): UserEntity?

    @Query(
        """
        SELECT users.* FROM users
        INNER JOIN current_user ON users.email = current_user.email
        WHERE current_user.id = 1
        LIMIT 1
        """
    )
    fun observeCurrentUser(): Flow<UserEntity?>

    @Query("DELETE FROM current_user")
    suspend fun clearCurrentUser()
}
