class BookmarkVMFactory(private val repo: BookmarkRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookmarkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookmarkViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
