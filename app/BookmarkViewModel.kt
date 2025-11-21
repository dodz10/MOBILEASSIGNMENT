import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BookmarkViewModel(private val repo: BookmarkRepository) : ViewModel() {


    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> get() = _bookmarks

    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> get() = _categories

    init {

        loadAll()
    }


    fun loadAll() {
        viewModelScope.launch {
            _bookmarks.value = repo.getAll()
            _categories.value = repo.getCategories()
        }
    }


    fun add(title: String, url: String, category: String) {
        if (title.isBlank() || url.isBlank() || category.isBlank()) return

        viewModelScope.launch {
            repo.addBookmark(Bookmark(title = title, url = url, category = category))
            loadAll()
        }
    }


    fun filter(category: String) {
        viewModelScope.launch {
            _bookmarks.value = if (category.isBlank()) {
                repo.getAll()
            } else {
                repo.filterByCategory(category)
            }
        }
    }


}
