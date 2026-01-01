package com.android.doctor.presentation.dashboard

import androidx.navigation.fragment.findNavController
import com.android.doctor.databinding.FragmentDoctorDashboardBinding
import com.android.doctor.presentation.dashboard.mvi.DoctorDashboardViewModel
import com.android.shared.navigation.navigateToLogin
import com.android.shared.presentation.base.BaseFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class DoctorDashboardFragment : BaseFragment<FragmentDoctorDashboardBinding>(FragmentDoctorDashboardBinding::inflate) {

    private val viewModel: DoctorDashboardViewModel by viewModel()

    override fun setupUI() {
        binding.cardViewPatients.setOnClickListener {
            findNavController().navigate(
                DoctorDashboardFragmentDirections.actionDoctorToPatients()
            )
        }

        binding.cardUploadReport.setOnClickListener {
            // Navigate to upload report (to be implemented)
        }


        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }
    }

    override fun observeData() {
        viewModel.logoutEvent.observe(viewLifecycleOwner) {
            navigateToLogin()
        }
    }
}