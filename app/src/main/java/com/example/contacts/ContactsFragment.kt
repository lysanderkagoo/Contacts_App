package com.example.contacts

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.contacts.databinding.FragmentContactsBinding
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ContactsFragment : Fragment() { // the layout it shows
    // The view can be destroyed while the Fragment lives on, so the binding can be null
    private var _binding: FragmentContactsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ContactsViewModel by activityViewModels { ContactsViewModel.Factory }
    private lateinit var adapter: ContactAdapter
//    private lateinit var searchStore: SearchStore

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactsBinding.inflate(layoutInflater) //    changed
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    // Like onCreate, but runs when the Fragment's view is ready
    @SuppressLint("SetTextI18n")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        searchStore = (requireActivity().application as ContactsApp).container.searchStore

        Log.d("Life", "onViewCreated")

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadContacts()
            binding.swipeRefresh.isRefreshing = false
        }
        adapter = ContactAdapter(
            onClick = { contact ->
                findNavController().navigate(
                    R.id.action_contacts_to_detail, // which way to go
                    bundleOf("contactId" to contact.id) // what to send
                )
            },
            onStarClick = { contact ->
                viewModel.toggleFavorite(contact)
            },
            onLongClick = { contact ->
                val updatedList = adapter.currentList.toMutableList()
                updatedList.removeAll { it.id == contact.id }
                adapter.submitList(updatedList) { updateEmptyView() }
            }
        )
        binding.switchFav.setOnClickListener {
            viewModel.toggleFavoritesFilter()
        }

        binding.contactList.layoutManager = LinearLayoutManager(requireContext())
        binding.contactList.adapter = adapter

        binding.retry.setOnClickListener { viewModel.loadContacts() }

        binding.editText.doAfterTextChanged { text ->
            viewModel.search(text.toString())
            viewModel.saveSearch(text.toString())
        }
        viewLifecycleOwner.lifecycleScope.launch {
            val search = viewModel.savedSearch()
            binding.editText.setText(search)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.favoriteCount.collect { count ->
                binding.favText.text = "Favorites: $count"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state -> render(state) }
            }
        }

    }

    // END OF onViewCreated

    private fun render(state: ContactsUiState) {
        binding.progress.isVisible = state is ContactsUiState.Loading
        binding.contactList.isVisible = state is ContactsUiState.Success
        binding.status.isVisible = state is ContactsUiState.Error
        binding.retry.isVisible = state is ContactsUiState.Error
        when (state) {
            is ContactsUiState.Loading -> Unit
            is ContactsUiState.Success -> {
                if(state.contacts.isEmpty()){
                    binding.noContactText.isVisible = true
//                    binding.contactList.isVisible = false
                }
                adapter.submitList(state.contacts)}
            is ContactsUiState.Error -> {
                binding.status.isVisible = true
                binding.status.text = state.message}
        }
    }

    // The view is gone: let go of the binding
    override fun onDestroyView() {
        super.onDestroyView()
        Log.d("Life", "onDestroyView")
        _binding = null
    }

    private fun updateEmptyView() {
        val isEmpty = adapter.currentList.isEmpty()

        binding.noContactText.isVisible = isEmpty
        binding.contactList.isVisible = !isEmpty
    }
}