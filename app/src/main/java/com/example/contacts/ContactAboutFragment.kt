package com.example.contacts

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.contacts.databinding.FragmentContactAboutBinding
import com.example.contacts.databinding.FragmentContactDetailBinding
import com.example.contacts.databinding.FragmentContactsBinding

class ContactAboutFragment : Fragment(R.layout.fragment_contact_about) {
    private var _binding: FragmentContactAboutBinding? = null
    private val binding get() = _binding!!
    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentContactAboutBinding.bind(view)
// The id the list screen sent (Step 5)
        val contactName = requireArguments().getString("contactName")
        binding.aboutName.text = "Contact #$contactName"
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}