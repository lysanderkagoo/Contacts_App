package com.example.contacts

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contacts.databinding.ActivityMainBinding
import com.google.android.material.divider.MaterialDividerItemDecoration
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var searchStore: SearchStore
    lateinit var adapter: ContactAdapter
    private var layoutGrid = true
    private val viewModel: ContactsViewModel by viewModels()
    private var countdownJob: Job? = null

//    private var contacts = emptyList<Contact>()
    @SuppressLint("InflateParams", "SetTextI18n", "ResourceAsColor")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        searchStore = SearchStore(applicationContext)
        setSupportActionBar(binding.toolBar)

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadContacts()
            binding.swipeRefresh.isRefreshing = false
        }

        adapter = ContactAdapter(
            onClick = { contact ->
                loadPosts(contact.id)
//                val intent = Intent(this, SecondActivity::class.java)
//                intent.putExtra("ContactName", contact.name)
//                intent.putExtra("ContactPhone", contact.phone)
//                intent.putExtra("Color", contact.isFavorite)
//                startActivity(intent)

                Toast.makeText(
                    this, "Calling ${contact.name}...",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onStarClick = { contact ->
                viewModel.toggleFavorite(contact)
                binding.status.isVisible = true
                binding.status.text
            },
            onLongClick = { contact ->
                val updatedList = adapter.currentList.toMutableList()
                updatedList.removeAll { it.id == contact.id }
                adapter.submitList(updatedList) { updateEmptyView() }
            }
        )
        binding.contactList.layoutManager = LinearLayoutManager(this)
        binding.contactList.adapter = adapter
        binding.retry.setOnClickListener { viewModel.loadContacts() }


//        adapter.submitList(contacts)
        binding.fab.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.add_contact, null)

            val nameInput = dialogView.findViewById<EditText>(R.id.nameInput)
            val phoneInput = dialogView.findViewById<EditText>(R.id.phoneInput)

//            AlertDialog.Builder(this)
//                .setView(dialogView)
//                .setPositiveButton("Save") { _, _ ->
//                    val name = nameInput.text.toString().trim()
//                    val phone = phoneInput.text.toString().trim()
//                    val newContact = Contact(
//                        id = (contacts.maxByOrNull { it.id }?.id ?: 0) + 1,
//                        name = name,
//                        phone = phone,
//                        isFavorite = false
//                    )
//                    val updatedList = adapter.currentList.toMutableList()
//                    updatedList.add(0, newContact)
//                    adapter.submitList(updatedList) {
//                        updateEmptyView()
//                        binding.contactList.scrollToPosition(0)
//                    }
//                }
//                .setNegativeButton("Cancel", null)
//                .show()

        }
        binding.switchFav.setOnCheckedChangeListener {_,_ ->
            viewModel.toggleFavoritesFilter()
//            if (isChecked) {
//                val updatedList = contacts.filter { it.isFavorite }
//                adapter.submitList(updatedList) { updateEmptyView() }
//            } else adapter.submitList(contacts) { updateEmptyView() }
        }

//        loadContacts()

//        lifecycleScope.launch {
//            val dupContact = List(100_000) {
//                Contact(id = it,
//                    name = "Contact ${(1..100_000).random()}",
//                    phone = "")
//            }
//            adapter.submitList(sortByName(dupContact))
//            Log.d("Thread", "List submitted")
//        }

        binding.freezeButton.setOnClickListener {
            binding.status.text = "Working..."
            Thread.sleep(3000) // BLOCKS the main thread for 3 seconds
            binding.status.text = "Done"
        }
        binding.smoothButton.setOnClickListener {
            Log.d("Thread", "smoothButton")
//            lifecycleScope.launch {
//                val name = loadName()  // 1 second
//                val phone = loadPhone() // 1 more second
//                binding.status.isVisible = true
//                binding.status.text = "$name, $phone" // shows after 2 seconds
//                Log.d("Thread", "${Thread.currentThread().name}")
//                withContext(Dispatchers.IO) {
//                    Log.d("Thread", "${Thread.currentThread().name}")
////                    Thread.sleep(3000)
//                }
//            }
            countdownJob = lifecycleScope.launch {
                binding.status.isVisible = true
                for(num in 5 downTo 1)
                {
                    binding.status.text = "$num"
                    delay(1000.milliseconds)
                }
                binding.status.text = "Go!"
//                binding.status.text = "Working...."
//                delay(3000.milliseconds) // SUSPENDS: the main thread stays free
//                binding.status.text = "Done"
            }
        }
        binding.stopButton.setOnClickListener {
            Log.d("Thread", "Stop button")
            countdownJob?.cancel()
        }
//


        Log.d("Order", "1")
        lifecycleScope.launch {
            Log.d("Order", "2")
            delay(1000.milliseconds)
            Log.d("Order", "4")
        }
        Log.d("Order", "3")


    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.uiState.collect { state -> render(state) }
        }
    }
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED){
            viewModel.favoriteCount.collect { count ->
                binding.favText.text = "Favorites: $count"
            }
        }
    }


    binding.editText.doAfterTextChanged { text ->
        viewModel.search(text.toString())
        lifecycleScope.launch { searchStore.save(binding.editText.text.toString()) }
    }

    lifecycleScope.launch {
        val saved = searchStore.lastSearch.first()
        binding.editText.setText(saved)

        val appCount = searchStore.incrementAppCount()
        Toast.makeText(this@MainActivity,"App opened $appCount times",
            Toast.LENGTH_SHORT)
            .show()
    }



    }

//     END OF onCreate


    @SuppressLint("SetTextI18n")
    private fun render(state: ContactsUiState) {
        binding.progress.isVisible = state is ContactsUiState.Loading
        binding.contactList.isVisible = state is ContactsUiState.Success
        binding.status.isVisible = state is ContactsUiState.Error
        binding.retry.isVisible = state is ContactsUiState.Error
        when (state) {
            is ContactsUiState.Loading -> Unit
            is ContactsUiState.Success -> {
                adapter.submitList(state.contacts)
            }
            is ContactsUiState.Error -> binding.status.text = state.message
        }
    }


    suspend fun loadName(): String {
        delay(1000.milliseconds) // pretend this is a slow server
        return "Asha"
    }
    suspend fun loadPhone(): String {
        delay(1000.milliseconds)
        return "98400 10001"
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.option_menu, menu)
        return true
    }
    var flag = true
    @SuppressLint("NotifyDataSetChanged", "SetTextI18n")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {
            R.id.sort ->
                {
                    viewModel.sortByName()
                    true
                }
            R.id.switchLayout -> {
                if(layoutGrid){
                    adapter.isGrid =false
                    binding.contactList.layoutManager = LinearLayoutManager(this)
                    binding.contactList.addItemDecoration(MaterialDividerItemDecoration(this,LinearLayoutManager.VERTICAL))
                    layoutGrid = false
                    item.title = "Switch to Grid"
                }
                else{
                    adapter.isGrid = true
                    binding.contactList.layoutManager = GridLayoutManager(this,2)
                    layoutGrid = true
                    item.title = "Switch to List"
                }
                adapter.notifyDataSetChanged()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun loadPosts(id:Int) {
        lifecycleScope.launch {
            binding.progress.isVisible = true
            try {
                delay(3000.milliseconds)
                val users = ApiClient.api.getPosts(id)
                val posts = users.map { Contact(id = it.id, name = "", phone = "") }
                binding.status.isVisible = true
                binding.status.text = "Total posts: ${posts.size}"
            } catch (e: HttpException) {
                showError("Server answered ${e.code()}")
            } catch (_: IOException) {
                showError("No connection. Check your internet.")
            } finally {
                binding.progress.isVisible = false
                Log.d("Thread", "Finally called")
            }
        }
    }
//    private fun loadContacts() {
//        lifecycleScope.launch {
//            binding.progress.isVisible = true
//            try {
//                val users = ApiClient.api.getUsers()
//                contacts = users.map { Contact(id = it.id, name = it.name, phone = it.phone) }
//
//                adapter.submitList(contacts)
//            } catch (e: HttpException) {
//                showError("Server answered ${e.code()}")
//            } catch (_: IOException) {
//                showError("No connection. Check your internet.")
//            } finally {
//                binding.progress.isVisible = false
//            }
//        }
//    }
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    private fun updateEmptyView() {
        val isEmpty = adapter.currentList.isEmpty()

        binding.noContactText.isVisible = isEmpty
        binding.contactList.isVisible = !isEmpty
    }
}