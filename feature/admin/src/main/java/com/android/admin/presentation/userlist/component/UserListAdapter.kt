package com.android.admin.presentation.userlist.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.android.admin.databinding.ItemUserBinding
import com.android.shared.data.model.User
import com.android.shared.presentation.base.BaseAdapter

class UserListAdapter(
    private val onDeleteClick: (User) -> Unit
) : BaseAdapter<User, ItemUserBinding>(UserDiffCallback()) {

    override fun createBinding(parent: ViewGroup): ItemUserBinding {
        return ItemUserBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    }

    override fun bind(binding: ItemUserBinding, item: User, position: Int) {
        binding.tvName.text = item.name
        binding.tvEmail.text = item.email
        binding.tvRole.text = "Role: ${item.role}"

        binding.btnDelete.setOnClickListener {
            onDeleteClick(item)
        }
    }

    private class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: User, newItem: User) =
            oldItem == newItem
    }
}