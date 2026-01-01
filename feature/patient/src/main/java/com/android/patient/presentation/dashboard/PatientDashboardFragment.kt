package com.android.patient.presentation.dashboard

import androidx.navigation.fragment.findNavController
import com.android.patient.databinding.FragmentPatientDashboardBinding
import com.android.patient.presentation.dashboard.mvi.PatientDashboardViewModel
import com.android.shared.navigation.navigateToLogin
import com.android.shared.presentation.base.BaseFragment
import org.koin.androidx.viewmodel.ext.android.viewModel

class PatientDashboardFragment : BaseFragment<FragmentPatientDashboardBinding>(FragmentPatientDashboardBinding::inflate) {

    private val viewModel: PatientDashboardViewModel by viewModel()

    override fun setupUI() {
        binding.cardViewReports.setOnClickListener {
            // Navigate to report list (to be implemented)
            findNavController().navigate(
                PatientDashboardFragmentDirections.actionPatientToReports()
            )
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