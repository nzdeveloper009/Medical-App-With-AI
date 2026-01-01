package com.android.patient.presentation.report.list.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.android.patient.databinding.ItemReportBinding
import com.android.shared.data.model.Report
import com.android.shared.presentation.base.BaseAdapter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportListAdapter(
    private val onReportClick: (Report) -> Unit
) : BaseAdapter<Report, ItemReportBinding>(ReportDiffCallback()) {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    override fun createBinding(parent: ViewGroup): ItemReportBinding {
        return ItemReportBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    }

    override fun bind(binding: ItemReportBinding, item: Report, position: Int) {
        binding.tvReportDate.text = dateFormat.format(Date(item.uploadedAt))
        binding.tvDoctorName.text = item.doctorName
        binding.tvAiStatus.text = "AI: ${item.aiClassification}"

//        // Load thumbnail
//        Glide.with(binding.ivXrayThumbnail)
//            .load(item.xrayImageUrl)
//            .into(binding.ivXrayThumbnail)

        binding.btnViewDetails.setOnClickListener {
            onReportClick(item)
        }

        binding.root.setOnClickListener {
            onReportClick(item)
        }
    }

    private class ReportDiffCallback : DiffUtil.ItemCallback<Report>() {
        override fun areItemsTheSame(oldItem: Report, newItem: Report) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Report, newItem: Report) =
            oldItem == newItem
    }
}
