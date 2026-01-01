package com.android.doctor.presentation.report.mvi

import android.graphics.Bitmap
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.android.doctor.domain.model.XrayAnalysisResultWithViz
import com.android.doctor.domain.usecases.AnalyzeXrayUseCase
import com.android.doctor.domain.usecases.UploadReportUseCase
import com.android.shared.presentation.base.BaseViewModel
import com.android.shared.util.Resource
import kotlinx.coroutines.launch

class UploadReportViewModel(
    private val analyzeXrayUseCase: AnalyzeXrayUseCase,
    private val uploadReportUseCase: UploadReportUseCase
) : BaseViewModel() {

    private val _analyzeStateWithViz = MutableLiveData<Resource<XrayAnalysisResultWithViz>>()
    val analyzeStateWithViz: LiveData<Resource<XrayAnalysisResultWithViz>> = _analyzeStateWithViz

    private val _uploadState = MutableLiveData<Resource<String>>()
    val uploadState: LiveData<Resource<String>> = _uploadState

    private var currentAnalysisResult: XrayAnalysisResultWithViz? = null

    fun analyzeXray(bitmap: Bitmap) {
        viewModelScope.launch {
            _analyzeStateWithViz.value = Resource.Loading()

            val result = analyzeXrayUseCase.invokeWithVisualization(bitmap)
            if (result.isSuccess) {
                currentAnalysisResult = result.getOrNull()
                _analyzeStateWithViz.value = Resource.Success(result.getOrNull()!!)
            } else {
                _analyzeStateWithViz.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Analysis failed"
                )
            }
        }
    }
    fun analyzeXrayWithVisualization(bitmap: Bitmap) {
        viewModelScope.launch {
            _analyzeStateWithViz.value = Resource.Loading()

            val result = analyzeXrayUseCase.invokeWithVisualization(bitmap)
            if (result.isSuccess) {
                currentAnalysisResult = result.getOrNull()
                _analyzeStateWithViz.value = Resource.Success(result.getOrNull()!!)
            } else {
                _analyzeStateWithViz.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Analysis failed"
                )
            }
        }
    }

    fun uploadReport(
        patientId: String,
        patientName: String,
        doctorId: String,
        doctorName: String,
        doctorSummary: String
    ) {
        viewModelScope.launch {
            val analysisResult = currentAnalysisResult

            if (analysisResult == null) {
                _uploadState.value = Resource.Error("Please analyze the X-ray first")
                return@launch
            }

            if (doctorSummary.isBlank()) {
                _uploadState.value = Resource.Error("Please add your professional summary")
                return@launch
            }

            _uploadState.value = Resource.Loading()

            val result = uploadReportUseCase(
                patientId = patientId,
                patientName = patientName,
                doctorId = doctorId,
                doctorName = doctorName,
                analysisResult = analysisResult,
                doctorSummary = doctorSummary
            )

            if (result.isSuccess) {
                _uploadState.value = Resource.Success(result.getOrNull()!!)
            } else {
                _uploadState.value = Resource.Error(
                    result.exceptionOrNull()?.message ?: "Upload failed"
                )
            }
        }
    }
}