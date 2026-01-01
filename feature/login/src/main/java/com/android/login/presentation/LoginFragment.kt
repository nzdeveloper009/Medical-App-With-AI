package com.android.login.presentation

import com.android.login.databinding.FragmentLoginBinding
import com.android.login.presentation.mvi.LoginViewModel
import com.android.shared.navigation.navigateToDashboard
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Resource
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.androidx.viewmodel.ext.android.viewModel


class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {

    private val viewModel: LoginViewModel by viewModel()

    override fun setupUI() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            viewModel.login(email, password)
        }
    }

    override fun observeData() {
        viewModel.loginState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnLogin.isEnabled = false
                }

                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true

                    val user = resource.data ?: return@observe
                    navigateToDashboard(user.role)
                }

                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    showToast(resource.message ?: "Login failed")
                }
            }
        }
    }

}