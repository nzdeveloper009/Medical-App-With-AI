package com.android.admin.presentation.userlist

import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.DividerItemDecoration
import com.android.admin.databinding.FragmentUserListBinding
import com.android.admin.presentation.userlist.component.UserListAdapter
import com.android.admin.presentation.userlist.mvi.UserListViewModel
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Resource
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.androidx.viewmodel.ext.android.viewModel


class UserListFragment : BaseFragment<FragmentUserListBinding>(FragmentUserListBinding::inflate){
    private val viewModel: UserListViewModel by viewModel()
    private val args: UserListFragmentArgs by navArgs()
    private val adapter by lazy {
        UserListAdapter(onDeleteClick = { user ->
            viewModel.deleteUser(user.id)
        })
    }

    override fun setupUI() {
        binding.recyclerView.adapter = adapter
        binding.recyclerView.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
    }

    override fun observeData() {
        viewModel.getUsersList(args.userType).observe(viewLifecycleOwner) { users ->
            if (users.isEmpty()) {
                binding.tvEmpty.show()
                binding.recyclerView.hide()
            } else {
                binding.tvEmpty.hide()
                binding.recyclerView.show()
                adapter.submitList(users)
            }
        }

        viewModel.deleteState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    showToast("User deleted successfully")
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    showToast(resource.message ?: "Failed to delete user")
                }
            }
        }
    }
}