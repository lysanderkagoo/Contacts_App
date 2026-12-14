package com.example.contacts

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contacts.databinding.ActivityMainBinding
import com.google.android.material.divider.MaterialDividerItemDecoration
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    lateinit var adapter: ContactAdapter
    private var layoutGrid = true
    private var contacts = emptyList<Contact>()
    @SuppressLint("InflateParams")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolBar)

        binding.swipeRefresh.setOnRefreshListener {
            loadContacts()
            binding.swipeRefresh.isRefreshing = false
        }

        adapter = ContactAdapter(
            onClick = { contact ->
                val intent = Intent(this, SecondActivity::class.java)
                intent.putExtra("ContactName", contact.name)
                intent.putExtra("ContactPhone", contact.phone)
                intent.putExtra("Color", contact.isFavorite)
                startActivity(intent)

                Toast.makeText(
                    this, "Calling ${contact.name}...",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onStarClick = { contact ->
                toggleFavorite(contact)
            },
            onLongClick = { contact ->
                val updatedList = adapter.currentList.toMutableList()
                updatedList.removeAll { it.id == contact.id }
                adapter.submitList(updatedList){ updateEmptyView() }
            }
        )
        binding.contactList.layoutManager = LinearLayoutManager(this)
        binding.contactList.adapter = adapter

        adapter.submitList(contacts)
        binding.fab.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.add_contact, null)

            val nameInput = dialogView.findViewById<EditText>(R.id.nameInput)
            val phoneInput = dialogView.findViewById<EditText>(R.id.phoneInput)

            AlertDialog.Builder(this)
                .setView(dialogView)
                .setPositiveButton("Save") { _, _ ->
                    val name = nameInput.text.toString().trim()
                    val phone = phoneInput.text.toString().trim()
                    val newContact = Contact(
                        id = (contacts.maxByOrNull { it.id }?.id ?: 0) + 1,
                        name = name,
                        phone = phone,
                        isFavorite = false
                    )
                    val updatedList = adapter.currentList.toMutableList()
                    updatedList.add(0, newContact)
                    adapter.submitList(updatedList) {
                        updateEmptyView()
                        binding.contactList.scrollToPosition(0)
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()

        }
        binding.switchFav.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val updatedList = contacts.filter { it.isFavorite }
                adapter.submitList(updatedList){updateEmptyView()}
            } else adapter.submitList(contacts){updateEmptyView()}
        }

        loadContacts()

    }
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.option_menu, menu)
        return true
    }
    var flag = true
    @SuppressLint("NotifyDataSetChanged")
    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {
            R.id.sort -> {
                if (flag) {
                    var contact = contacts
                    contact = contact.sortedBy { it.name }
                    adapter.submitList(contact)
                    flag = false
                }
                else {
                    adapter.submitList(contacts)
                    flag = true}
                true
            }

            R.id.switchLayout -> {
                if(layoutGrid){
                    adapter.isGrid =false
                    binding.contactList.layoutManager = LinearLayoutManager(this)
                    binding.contactList.addItemDecoration(MaterialDividerItemDecoration(this, LinearLayoutManager.VERTICAL))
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
    private fun toggleFavorite(contact: Contact) {
        contacts = contacts.map {
            if (it.id == contact.id)
            {
                it.copy(isFavorite = !it.isFavorite)
            }
            else it
        }
        adapter.submitList(contacts){updateEmptyView()}
    }

    private fun loadContacts() {
        binding.progress.isVisible = true
        ApiClient.api.getUsers().enqueue(object : Callback<List<UserDto>> {
            override fun onResponse(call: Call<List<UserDto>>, response:Response<List<UserDto>>) {
                binding.retry.isVisible = false
                binding.progress.isVisible = false
                val users = response.body()
                if (response.isSuccessful && users != null) {
                    contacts = users.map { Contact(id = it.id, name = it.name,phone = it.phone) }

                    adapter.submitList(contacts){
                        updateEmptyView()
                    }
                } else {
                    Toast.makeText(this@MainActivity, "Error ${response.code()}",
                        Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<List<UserDto>>, t: Throwable) {
                binding.retry.isVisible = true
                adapter.currentList.toMutableList().apply {
                    if (isEmpty()) {
                        binding.noContactText.visibility = View.VISIBLE
                    }
                    adapter.submitList(this)
                }
                binding.retry.setOnClickListener {
                    loadContacts()
                }
                binding.progress.isVisible = false
                Toast.makeText(this@MainActivity, "Error : ${t.message}",
                    Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun updateEmptyView() {
        val isEmpty = adapter.currentList.isEmpty()

        binding.noContactText.isVisible = isEmpty
        binding.contactList.isVisible = !isEmpty
    }
}