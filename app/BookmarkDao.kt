package com.example.myapplication

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface BookmarkDao {

    @Insert
    suspend fun insertBookmark(bookmark: Bookmark)

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarks(): List<Bookmark>

    @Query("SELECT DISTINCT category FROM bookmarks")
    suspend fun getCategories(): List<String>

    @Query("SELECT * FROM bookmarks WHERE category = :category")
    suspend fun getBookmarksByCategory(category: String): List<Bookmark>
}
