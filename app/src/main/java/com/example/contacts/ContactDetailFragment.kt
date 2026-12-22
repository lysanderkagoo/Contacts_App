package com.example.contacts

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.contacts.databinding.FragmentContactDetailBinding
import kotlinx.coroutines.launch
import androidx.core.net.toUri
import androidx.fragment.app.activityViewModels

class ContactDetailFragment : Fragment() {
    private var _binding: FragmentContactDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactsViewModel by activityViewModels {
        ContactsViewModel.Factory }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d("TAG", "onCreateView")
        _binding = FragmentContactDetailBinding.inflate(layoutInflater)
        return binding.root
    }
    private var phoneToCall: String? = null
    private val callPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            if (isGranted) {
                phoneToCall?.let { makeCall(it) }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Call permission denied",
                    Toast.LENGTH_SHORT
                ).show()
            }
            phoneToCall = null
        }
    private fun checkCallPermission(phone: String) {

        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CALL_PHONE
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            makeCall(phone)
        } else {
            phoneToCall = phone
            callPermissionLauncher.launch(
                Manifest.permission.CALL_PHONE
            )
        }
    }
    private fun makeCall(phone: String) {
        val intent = Intent(
            Intent.ACTION_CALL,
            "tel:$phone".toUri()
        )
        startActivity(intent)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        Log.d("TAG", "onViewCreated")
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentContactDetailBinding.bind(view)
        val contactId = requireArguments().getInt("contactId")
// NEW: watch the shared state, and show this contact whenever it changes
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val contact = (state as? ContactsUiState.Success)
                        ?.contacts
                        ?.find { it.id == contactId }
                    if (contact != null) show(contact)
                }
            }
        }

        binding.callButton.setOnClickListener {
            checkCallPermission("7305268843")
        }

    }

    // END OF onCreateView

    private fun show(contact: Contact) {
        binding.detailName.text = contact.name
        binding.detailPhone.text = contact.phone
        binding.detailStar.text =
            if (contact.isFavorite) "Unstar" else "Star"
        binding.detailStar.setOnClickListener {
            viewModel.toggleFavorite(contact) }
    }
    override fun onDestroyView() {
        Log.d("TAG", "onDestroyView")
        super.onDestroyView()
        _binding = null
    }
}
