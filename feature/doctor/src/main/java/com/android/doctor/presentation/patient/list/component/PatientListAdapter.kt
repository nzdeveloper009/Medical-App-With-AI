package com.android.doctor.presentation.patient.list.component

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import com.android.doctor.databinding.ItemPatientBinding
import com.android.doctor.domain.model.PatientWithUser
import com.android.shared.presentation.base.BaseAdapter

class PatientListAdapter(
    private val onUploadClick: (PatientWithUser) -> Unit
) : BaseAdapter<PatientWithUser, ItemPatientBinding>(PatientDiffCallback()) {

    private var originalList = listOf<PatientWithUser>()
    private var filteredList = listOf<PatientWithUser>()

    override fun submitList(list: List<PatientWithUser>?) {
        originalList = list ?: emptyList()
        filteredList = originalList
        super.submitList(filteredList)
    }

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            originalList
        } else {
            originalList.filter {
                it.user.name.contains(query, ignoreCase = true) ||
                        it.user.email.contains(query, ignoreCase = true)
            }
        }
        super.submitList(filteredList)
    }

    override fun createBinding(parent: ViewGroup): ItemPatientBinding {
        return ItemPatientBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
    }

    override fun bind(binding: ItemPatientBinding, item: PatientWithUser, position: Int) {
        binding.tvPatientName.text = item.user.name
        binding.tvPatientInfo.text = buildString {
            append("Email: ${item.user.email}")
        }
        binding.tvInitials.text = item.user.name.split(" ")
            .mapNotNull { it.firstOrNull() }
            .take(2)
            .joinToString("")
            .uppercase()

        binding.tvReportsCount.text = "${item.reportsCount} Reports"

        binding.btnUploadReport.setOnClickListener {
            onUploadClick(item)
        }
    }

    private class PatientDiffCallback : DiffUtil.ItemCallback<PatientWithUser>() {
        override fun areItemsTheSame(oldItem: PatientWithUser, newItem: PatientWithUser) =
            oldItem.user.id == newItem.user.id

        override fun areContentsTheSame(oldItem: PatientWithUser, newItem: PatientWithUser) =
            oldItem == newItem
    }
}