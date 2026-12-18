package com.netflix.clone.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.netflix.clone.data.local.entity.list.UserListEntity

@Dao
interface UserListDao {
    @Upsert
    suspend fun insertAll(trending: List<UserListEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(item: UserListEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM user_list WHERE listId = :mediaId AND mediaType = :mediaType)")
    suspend fun contains(mediaId: Int, mediaType: String): Boolean

    @Query("DELETE FROM user_list WHERE listId = :mediaId AND mediaType = :mediaType")
    suspend fun delete(mediaId: Int, mediaType: String)

    @Query("SELECT * FROM user_list ORDER BY id DESC")
    fun pagingSource(): PagingSource<Int, UserListEntity>

    @Query("DELETE FROM user_list")
    suspend fun clearAll()
}
