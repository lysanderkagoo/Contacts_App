package com.example.contacts

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.contacts.databinding.ItemContactBinding
import com.example.contacts.databinding.ItemContactGridBinding

class ContactAdapter(
    private val onClick: (Contact) -> Unit,
    private val onStarClick: (Contact) -> Unit,
    private val onLongClick: (Contact) -> Unit
) : ListAdapter<Contact, RecyclerView.ViewHolder>(DIFF) {

    var isGrid = false
    class ContactViewHolder(val binding: ItemContactBinding) :
        RecyclerView.ViewHolder(binding.root)
    class ContactGridViewHolder(val binding: ItemContactGridBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun getItemViewType(position: Int): Int {
        return if (isGrid) 1
        else 0
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):
            RecyclerView.ViewHolder {

        val inflater = LayoutInflater.from(parent.context)
        return if(viewType == 1){
            ContactGridViewHolder(ItemContactGridBinding.inflate(inflater,parent,false))
            }
        else {
            ContactViewHolder(ItemContactBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val contact = getItem(position)

        when (holder){
            is ContactViewHolder ->
                {
                    holder.binding.name.text = contact.name

                    if (contact.phone.isEmpty()) {
                        holder.binding.phone.visibility = View.GONE
                    } else {
                        holder.binding.phone.visibility = View.VISIBLE
                        holder.binding.phone.text = contact.phone
                    }

//                    holder.binding.avatar.text = contact.name.first().toString()

                    holder.binding.avatar.setBackgroundResource(
                        if (contact.isFavorite) R.drawable.bg_avatar_fav
                        else R.drawable.bg_avatar
                    )

                    holder.binding.star.setImageResource(
                        if (contact.isFavorite) R.drawable.baseline_star_24
                        else R.drawable.baseline_star_border_24
                    )
                    holder.binding.contact.setOnLongClickListener {deleteContact(holder,contact)}
                    holder.binding.root.setOnClickListener { onClick(contact) }
                    holder.binding.star.setOnClickListener { onStarClick(contact) }
                }
            is ContactGridViewHolder ->
            {
                holder.binding.name.text = contact.name
                holder.binding.avatar.text = contact.name.first().toString()

                holder.binding.avatar.setBackgroundResource(
                    if (contact.isFavorite) R.drawable.bg_avatar_fav
                    else R.drawable.bg_avatar
                )

                holder.binding.root.setOnClickListener { onClick(contact) }
                holder.binding.root.setOnLongClickListener { deleteContact(holder,contact) }
            }
        }
    }

    private fun deleteContact(holder: RecyclerView.ViewHolder,contact: Contact): Boolean {
        AlertDialog.Builder(holder.itemView.context)
            .setTitle("Delete Contact")
            .setMessage("Delete this contact?")
            .setPositiveButton("Delete") { dialog, _ ->
                onLongClick(contact)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
        return true
    }
    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Contact>() {
            // Same person? Compare the id.
            override fun areItemsTheSame(oldItem: Contact, newItem: Contact) =
                oldItem.id == newItem.id
            // Same person, but did anything on screen change?
            override fun areContentsTheSame(oldItem: Contact, newItem:
            Contact) =
                oldItem == newItem
        }
    }
}