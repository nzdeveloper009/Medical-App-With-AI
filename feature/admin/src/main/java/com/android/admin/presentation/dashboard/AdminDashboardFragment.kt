package com.android.admin.presentation.dashboard

import androidx.navigation.fragment.findNavController
import com.android.admin.databinding.FragmentAdminDashboardBinding
import com.android.admin.presentation.dashboard.mvi.AdminDashboardViewModel
import com.android.shared.navigation.navigateToLogin
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Constants
import org.koin.androidx.viewmodel.ext.android.viewModel


class AdminDashboardFragment : BaseFragment<FragmentAdminDashboardBinding>(FragmentAdminDashboardBinding::inflate) {

    private val viewModel: AdminDashboardViewModel by viewModel()

    override fun setupUI() {
        binding.cardAddDoctor.setOnClickListener {
            val action = AdminDashboardFragmentDirections.actionAdminToAddUser(Constants.ROLE_DOCTOR)
            findNavController().navigate(action)
        }

        binding.cardAddPatient.setOnClickListener {
            val action = AdminDashboardFragmentDirections.actionAdminToAddUser(Constants.ROLE_PATIENT)
            findNavController().navigate(action)
        }

        binding.cardViewDoctors.setOnClickListener {
            val action = AdminDashboardFragmentDirections.actionAdminToUserList(Constants.ROLE_DOCTOR)
            findNavController().navigate(action)
        }

        binding.cardViewPatients.setOnClickListener {
            val action = AdminDashboardFragmentDirections.actionAdminToUserList(Constants.ROLE_PATIENT)
            findNavController().navigate(action)
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }
    }

    override fun observeData() {
        viewModel.logoutEvent.observe(viewLifecycleOwner) {
            navigateToLogin()
//            findNavController().navigate(R.id.action_doctor_to_login)
        }
    }

}