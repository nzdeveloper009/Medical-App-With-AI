package com.android.doctor.presentation.patient.list

import androidx.core.widget.addTextChangedListener
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.DividerItemDecoration
import com.android.doctor.databinding.FragmentPatientListBinding
import com.android.doctor.presentation.patient.list.component.PatientListAdapter
import com.android.doctor.presentation.patient.list.mvi.PatientListViewModel
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.androidx.viewmodel.ext.android.viewModel


class PatientListFragment :
    BaseFragment<FragmentPatientListBinding>(FragmentPatientListBinding::inflate) {

    private val viewModel: PatientListViewModel by viewModel()

    private val adapter by lazy {
        PatientListAdapter(
            onUploadClick = { patient ->
                // Navigate to upload report
                val action = PatientListFragmentDirections.actionPatientsToUploadReport(
                        patientId = patient.user.id,
                        patientName = patient.user.name
                    )
                findNavController().navigate(action)
            }
        )
    }

    override fun setupUI() {
        binding.recyclerViewPatients.adapter = adapter
        binding.recyclerViewPatients.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )

        // Search functionality
        binding.etSearch.addTextChangedListener { text ->
            adapter.filter(text.toString())
        }
    }

    override fun observeData() {
        viewModel.patients.observe(viewLifecycleOwner) { patients ->
            if (patients.isEmpty()) {
                binding.layoutEmpty.show()
                binding.recyclerViewPatients.hide()
            } else {
                binding.layoutEmpty.hide()
                binding.recyclerViewPatients.show()
                adapter.submitList(patients)
                binding.tvPatientCount.text = "${patients.size} patients"
            }
        }
    }

}