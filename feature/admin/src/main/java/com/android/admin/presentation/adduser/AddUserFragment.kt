package com.android.admin.presentation.adduser

import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.android.admin.databinding.FragmentAddUserBinding
import com.android.admin.presentation.adduser.mvi.AddUserViewModel
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Constants
import com.android.shared.util.Resource
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.androidx.viewmodel.ext.android.viewModel


class AddUserFragment : BaseFragment<FragmentAddUserBinding>(FragmentAddUserBinding::inflate) {

    private val viewModel: AddUserViewModel by viewModel()
    private val args: AddUserFragmentArgs by navArgs()

    override fun setupUI() {
        setupUIBasedOnUserType()

        binding.btnSubmit.setOnClickListener {
            if (args.userType == Constants.ROLE_DOCTOR) {
                addDoctor()
            } else {
                addPatient()
            }
        }
    }

    private fun setupUIBasedOnUserType() {
        if (args.userType == Constants.ROLE_DOCTOR) {
            binding.tvTitle.text = "Add Doctor"
            binding.tilSpecialization.show()
            binding.tilLicenseNumber.show()
            binding.tilAge.hide()
            binding.tilGender.hide()
            binding.tilBloodGroup.hide()
        } else {
            binding.tvTitle.text = "Add Patient"
            binding.tilSpecialization.hide()
            binding.tilLicenseNumber.hide()
            binding.tilAge.show()
            binding.tilGender.show()
            binding.tilBloodGroup.show()
        }
    }

    private fun addDoctor() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val specialization = binding.etSpecialization.text.toString().trim()
        val licenseNumber = binding.etLicenseNumber.text.toString().trim()

        viewModel.addDoctor(email, password, name, specialization, licenseNumber)
    }

    private fun addPatient() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val name = binding.etName.text.toString().trim()
        val age = binding.etAge.text.toString().toIntOrNull() ?: 0
        val gender = binding.etGender.text.toString().trim()
        val bloodGroup = binding.etBloodGroup.text.toString().trim()

        viewModel.addPatient(email, password, name, age, gender, bloodGroup)
    }


    override fun observeData() {
        viewModel.addUserState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnSubmit.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    showToast("User added successfully")
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnSubmit.isEnabled = true
                    showToast(resource.message ?: "Failed to add user")
                }
            }
        }
    }


}