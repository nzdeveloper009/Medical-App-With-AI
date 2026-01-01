package com.android.patient.presentation.report.list

import androidx.navigation.fragment.findNavController
import com.android.patient.databinding.FragmentReportListBinding
import com.android.patient.presentation.report.list.component.ReportListAdapter
import com.android.patient.presentation.report.list.mvi.ReportListViewModel
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.androidx.viewmodel.ext.android.viewModel

class ReportListFragment : BaseFragment<FragmentReportListBinding>(FragmentReportListBinding::inflate) {

    private val viewModel: ReportListViewModel by viewModel()

    private val adapter by lazy {
        ReportListAdapter(
            onReportClick = { report ->
                val action = ReportListFragmentDirections.actionReportsToDetail(reportId = report.id)
                findNavController().navigate(action)
            }
        )
    }

    override fun setupUI() {
        binding.recyclerViewReports.adapter = adapter
    }

    override fun observeData() {
        viewModel.reports.observe(viewLifecycleOwner) { reports ->
            binding.progressBar.hide()

            if (reports.isEmpty()) {
                binding.layoutEmpty.show()
                binding.recyclerViewReports.hide()
                binding.tvReportCount.text = "0 reports"
            } else {
                binding.layoutEmpty.hide()
                binding.recyclerViewReports.show()
                adapter.submitList(reports)
                binding.tvReportCount.text = "${reports.size} reports"
            }
        }
    }
}