package com.idz.talkstock.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.idz.talkstock.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Query("SELECT * FROM User WHERE id = :id")
    fun getUserById(id: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: User)

    @Query("SELECT * FROM User WHERE id IN (:ids)")
    fun getUsersByIdsFlow(ids: List<String>): Flow<List<User>>

    @Query("SELECT id FROM User WHERE id IN (:ids)")
    fun getExistingUserIds(ids: List<String>): List<String>
}
