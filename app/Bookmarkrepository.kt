package com.example.myapplication

class BookmarkRepository(private val dao: BookmarkDao) {

    suspend fun addBookmark(bookmark: Bookmark) {
        dao.insertBookmark(bookmark)
    }

    suspend fun getAll(): List<Bookmark> {
        return dao.getAllBookmarks()
    }

    suspend fun getCategories(): List<String> {
        return dao.getCategories()
    }

    suspend fun filterByCategory(category: String): List<Bookmark> {
        return dao.getBookmarksByCategory(category)
    }
}
