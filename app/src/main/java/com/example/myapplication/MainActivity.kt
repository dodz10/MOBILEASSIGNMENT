import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.Bookmark.db.BookmarkDatabase
import com.example.Bookmark.model.Bookmark
import com.example.Bookmark.ui.BookmarkAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var db: Appdatabase
    private lateinit var listView: ListView
    private lateinit var spinner: Spinner
    private lateinit var adapter: BookmarkAdapter
    private var currentList: List<Bookmark> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = BookmarkDatabase.getDatabase(this)

        val etTitle = findViewById<EditText>(R.id.etTitle)
        val etUrl = findViewById<EditText>(R.id.etUrl)
        val etCategory = findViewById<EditText>(R.id.etCategory)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnShowAll = findViewById<Button>(R.id.btnShowAll)
        spinner = findViewById(R.id.spinnerCategories)
        listView = findViewById(R.id.listView)

        btnAdd.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val url = etUrl.text.toString().trim()
            val cat = etCategory.text.toString().trim().ifEmpty { "Uncategorized" }
            if (title.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "Please enter title and URL", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bookmark = Bookmark(title = title, url = url, category = cat)
            lifecycleScope.launch {
                db.bookmarkDao().insert(bookmark)
                withContext(Dispatchers.Main) {
                    etTitle.text.clear(); etUrl.text.clear(); etCategory.text.clear()
                    loadAll()
                }
            }
        }

        btnFilter.setOnClickListener {
            val selected = spinner.selectedItem as? String
            if (selected == null || selected == "(All)") {
                loadAll()
            } else {
                lifecycleScope.launch {
                    val filtered = db.bookmarkDao().getByCategory(selected)
                    withContext(Dispatchers.Main) { showList(filtered) }
                }
            }
        }

        btnShowAll.setOnClickListener { loadAll() }

        listView.setOnItemClickListener { _, _, position, _ ->
            val bm = currentList[position]
            val url = bm.url

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }


        loadAll()
        refreshSpinner()
    }

    private fun showList(list: List<Bookmark>) {
        currentList = list
        adapter = BookmarkAdapter(this, list)
        listView.adapter = adapter
    }

    private fun loadAll() {
        lifecycleScope.launch {
            val all = db.bookmarkDao().getAll()
            withContext(Dispatchers.Main) { showList(all); refreshSpinner() }
        }
    }

    private fun refreshSpinner() {
        lifecycleScope.launch {
            val cats = db.bookmarkDao().getCategories().toMutableList()

            val unique = mutableListOf<String>()
            unique.add("(All)")
            for (c in cats) if (!unique.contains(c)) unique.add(c)
            withContext(Dispatchers.Main) {
                val spAdapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_item, unique)
                spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                spinner.adapter = spAdapter
            }
        }
    }
}