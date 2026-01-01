package com.android.patient.presentation.report.detail

import android.graphics.Bitmap
import android.graphics.Color
import androidx.navigation.fragment.navArgs
import com.android.patient.databinding.FragmentReportDetailBinding
import com.android.patient.presentation.report.detail.mvi.ReportDetailViewModel
import com.android.shared.data.model.Report
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Resource
import com.bumptech.glide.Glide
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.graphics.toColorInt
import com.android.shared.util.ImageUtils
import com.android.shared.util.show
import com.android.shared.util.showToast


class ReportDetailFragment :
    BaseFragment<FragmentReportDetailBinding>(FragmentReportDetailBinding::inflate) {

    private val viewModel: ReportDetailViewModel by viewModel()
    private val args: ReportDetailFragmentArgs by navArgs()
    private val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' hh:mm a", Locale.getDefault())
    private var showingHeatmap = false

    override fun setupUI() {
        viewModel.loadReport(args.reportId)

        // Toggle between original X-ray and heatmap
        binding.btnToggleView.setOnClickListener {
            toggleImageView()
        }
    }

    override fun observeData() {
        viewModel.reportState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    showToast("Loading")
                }
                is Resource.Success -> {
                    showToast("Success loading")
                    val report = resource.data ?: return@observe
                    displayReport(report)
                }
                is Resource.Error -> {
                    showToast(resource.message ?: "Failed to load report")
                }
            }
        }
    }

    private fun displayReport(report: com.android.shared.data.model.Report) {
        // Decode and display original X-ray
        val xrayBitmap = ImageUtils.base64ToBitmap(report.xrayImageBase64)
        val heatmapBitmap = ImageUtils.base64ToBitmap(report.heatmapImageBase64)

        if (xrayBitmap != null) {
            binding.ivXrayImage.setImageBitmap(xrayBitmap)
            binding.ivXrayImage.tag = xrayBitmap  // Store for toggle
        }

        if (heatmapBitmap != null) {
            binding.ivXrayImage.tag = mapOf(
                "original" to xrayBitmap,
                "heatmap" to heatmapBitmap
            )
        }

        // Report info
        binding.tvDate.text = dateFormat.format(Date(report.uploadedAt))
        binding.tvDoctor.text = report.doctorName

        // AI Classification Badge
        binding.tvClassification.text = report.aiClassification
        binding.tvConfidence.text = "Confidence: ${"%.1f".format(report.aiConfidence)}%"

        // Color code classification
        if (report.aiClassification == "Abnormal") {
            binding.cardClassificationBadge.setCardBackgroundColor(
                "#FFEBEE".toColorInt()
            )
            binding.tvClassification.setTextColor("#F44336".toColorInt())
        } else {
            binding.cardClassificationBadge.setCardBackgroundColor(
                "#E8F5E9".toColorInt()
            )
            binding.tvClassification.setTextColor("#4CAF50".toColorInt())
        }

        // AI Analysis
        binding.tvAiResult.text = report.aiDetails

        // Doctor Summary
        binding.tvDoctorSummary.text = report.doctorSummary

        // Show toggle button if heatmap available
        if (heatmapBitmap != null) {
            binding.btnToggleView.show()
        }
    }

    private fun toggleImageView() {
        val imageMap = binding.ivXrayImage.tag as? Map<*, *>

        if (imageMap != null) { showingHeatmap = !showingHeatmap

            if (showingHeatmap) {
                binding.ivXrayImage.setImageBitmap(imageMap["heatmap"] as? Bitmap)
                binding.btnToggleView.text = "Show Original"
                binding.tvImageLabel.text = "AI Heatmap Analysis"
            } else {
                binding.ivXrayImage.setImageBitmap(imageMap["original"] as? Bitmap)
                binding.btnToggleView.text = "Show AI Analysis"
                binding.tvImageLabel.text = "Original X-Ray"
            }
        }
    }



}
