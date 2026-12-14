package com.example.contacts

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contacts.databinding.ActivityMainBinding
import com.example.contacts.databinding.ActivitySecondBinding
import com.google.android.material.divider.MaterialDividerItemDecoration

class SecondActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySecondBinding
    private lateinit var adapter: ContactAdapter
    private var contacts = SampleData.contacts
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySecondBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val contactName = intent.getStringExtra("ContactName")
        val contactPhone = intent.getStringExtra("ContactPhone")
        val fav = intent.getStringExtra("Color")


        if(fav == "true") binding.avatar.setBackgroundResource(R.drawable.bg_avatar_fav)
        else binding.avatar.setBackgroundResource(R.drawable.bg_avatar)
        binding.avatar.text = contactName?.first().toString()
        binding.name.text = contactName
        binding.phone.text = contactPhone



    }
}