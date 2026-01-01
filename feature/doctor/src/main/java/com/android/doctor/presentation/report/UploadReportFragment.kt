package com.android.doctor.presentation.report

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.android.doctor.databinding.FragmentUploadReportBinding
import com.android.doctor.presentation.report.mvi.UploadReportViewModel
import com.android.shared.domain.repository.AuthRepository
import com.android.shared.presentation.base.BaseFragment
import com.android.shared.util.Resource
import com.android.shared.util.hide
import com.android.shared.util.show
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.core.graphics.toColorInt


class UploadReportFragment : BaseFragment<FragmentUploadReportBinding>(FragmentUploadReportBinding::inflate) {


    private val viewModel: UploadReportViewModel by viewModel()
    private val args: UploadReportFragmentArgs by navArgs()
    private val authRepository: AuthRepository by inject()

    private var selectedImageUri: Uri? = null
    private var selectedImageBitmap: Bitmap? = null

    private val imagePickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            displaySelectedImage(it)
        }
    }


    override fun setupUI() {
        // Set patient info
        binding.tvPatientName.text = args.patientName
        binding.tvPatientDetails.text = "Patient ID: ${args.patientId}"

        // Select image button
        binding.btnSelectImage.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        // Remove image button
        binding.fabRemoveImage.setOnClickListener {
            clearSelectedImage()
        }

        // Analyze button
        binding.btnAnalyze.setOnClickListener {
            selectedImageBitmap?.let { bitmap ->
//                viewModel.analyzeXray(bitmap)
                viewModel.analyzeXrayWithVisualization(bitmap)
            }
        }

        // Upload report button
        binding.btnUploadReport.setOnClickListener {
            uploadReport()
        }
    }

    private fun displaySelectedImage(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            selectedImageBitmap = bitmap

            binding.ivXrayPreview.setImageBitmap(bitmap)
            binding.ivXrayPreview.show()
            binding.layoutUploadPlaceholder.hide()
            binding.fabRemoveImage.show()
            binding.btnAnalyze.isEnabled = true
        } catch (e: Exception) {
            showToast("Failed to load image")
            e.printStackTrace()
        }
    }

    private fun clearSelectedImage() {
        selectedImageUri = null
        selectedImageBitmap = null
        binding.ivXrayPreview.hide()
        binding.layoutUploadPlaceholder.show()
        binding.fabRemoveImage.hide()
        binding.btnAnalyze.isEnabled = false
        binding.cardAiResult.hide()
        binding.cardDoctorSummary.hide()
        binding.btnUploadReport.hide()
    }

    private fun uploadReport() {
        val summary = binding.etDoctorSummary.text.toString().trim()

        if (summary.isEmpty()) {
            showToast("⚠️ Please add your professional summary")
            return
        }

        val currentUser = authRepository.getCurrentUser()
        if (currentUser == null) {
            showToast("❌ User not logged in")
            return
        }

        viewModel.uploadReport(
            patientId = args.patientId,
            patientName = args.patientName,
            doctorId = currentUser.uid,
            doctorName = currentUser.displayName ?: "Doctor",
            doctorSummary = summary
        )
    }

    override fun observeData() {
        // Analyze state
        viewModel.analyzeStateWithViz.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.cardProgress.show()
                    binding.tvProgressMessage.text = "Analyzing with AI..."
                }
                is Resource.Success -> {
                    binding.cardProgress.hide()
                    val result = resource.data ?: return@observe

                    // Display AI results
                    binding.tvAiResult.text = result.details
                    binding.cardAiResult.show()

                    // Display heatmap visualization
                    binding.ivHeatmap.setImageBitmap(result.heatmapImage)
                    binding.tvClassificationValue.text = result.classification

                    // Color code based on classification
                    if (result.classification == "Abnormal") {
                        binding.tvClassificationValue.setTextColor(
                            "#F44336".toColorInt()
                        )
                        binding.cardClassificationBadge.setCardBackgroundColor(
                            "#FFEBEE".toColorInt()
                        )
                    } else {
                        binding.tvClassificationValue.setTextColor(
                            "#4CAF50".toColorInt()
                        )
                        binding.cardClassificationBadge.setCardBackgroundColor(
                            "#E8F5E9".toColorInt()
                        )
                    }

                    binding.cardVisualization.show()
                    binding.cardDoctorSummary.show()
                    binding.btnUploadReport.show()

                    showToast("✓ Analysis complete: ${result.classification}")
                }
                is Resource.Error -> {
                    binding.cardProgress.hide()
                    showToast(resource.message ?: "❌ Analysis failed")
                }
            }
        }

        // Upload state
        viewModel.uploadState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.cardProgress.show()
                    binding.tvProgressMessage.text = "Uploading report..."
                    binding.btnUploadReport.isEnabled = false
                }
                is Resource.Success -> {
                    binding.cardProgress.hide()
                    showToast("✅ Report uploaded successfully!")

                    // Navigate back
                    findNavController().navigateUp()
                }
                is Resource.Error -> {
                    binding.cardProgress.hide()
                    binding.btnUploadReport.isEnabled = true
                    showToast(resource.message ?: "❌ Upload failed")
                }
            }
        }
    }

}
