package com.android.shared.dummy

import com.android.shared.data.model.Patient
import com.android.shared.data.model.Report
import com.android.shared.data.model.User
import com.android.shared.util.Constants

/*object DummyDataProvider {

    // ============================================
    // DUMMY PATIENTS
    // ============================================

    fun getDummyPatients(): List<User> {
        return listOf(
            User(
                id = "patient_1",
                email = "john.doe@email.com",
                name = "John Doe",
                role = Constants.ROLE_PATIENT,
                createdAt = System.currentTimeMillis() - 86400000 * 30 // 30 days ago
            ),
            User(
                id = "patient_2",
                email = "sarah.smith@email.com",
                name = "Sarah Smith",
                role = Constants.ROLE_PATIENT,
                createdAt = System.currentTimeMillis() - 86400000 * 25
            ),
            User(
                id = "patient_3",
                email = "michael.johnson@email.com",
                name = "Michael Johnson",
                role = Constants.ROLE_PATIENT,
                createdAt = System.currentTimeMillis() - 86400000 * 20
            ),
            User(
                id = "patient_4",
                email = "emily.davis@email.com",
                name = "Emily Davis",
                role = Constants.ROLE_PATIENT,
                createdAt = System.currentTimeMillis() - 86400000 * 15
            ),
            User(
                id = "patient_5",
                email = "robert.wilson@email.com",
                name = "Robert Wilson",
                role = Constants.ROLE_PATIENT,
                createdAt = System.currentTimeMillis() - 86400000 * 10
            )
        )
    }

    fun getDummyPatientDetails(): Map<String, Patient> {
        return mapOf(
            "patient_1" to Patient(
                id = "patient_1",
                userId = "patient_1",
                age = 45,
                gender = "Male",
                bloodGroup = "O+"
            ),
            "patient_2" to Patient(
                id = "patient_2",
                userId = "patient_2",
                age = 32,
                gender = "Female",
                bloodGroup = "A+"
            ),
            "patient_3" to Patient(
                id = "patient_3",
                userId = "patient_3",
                age = 58,
                gender = "Male",
                bloodGroup = "B-"
            ),
            "patient_4" to Patient(
                id = "patient_4",
                userId = "patient_4",
                age = 28,
                gender = "Female",
                bloodGroup = "AB+"
            ),
            "patient_5" to Patient(
                id = "patient_5",
                userId = "patient_5",
                age = 51,
                gender = "Male",
                bloodGroup = "O-"
            )
        )
    }

    // ============================================
    // DUMMY REPORTS
    // ============================================

    fun getDummyReports(patientId: String = "patient_1"): List<Report> {
        return listOf(
            Report(
                id = "report_1",
                patientId = patientId,
                patientName = getPatientName(patientId),
                doctorId = "doctor_1",
                doctorName = "Dr. Sarah Johnson",
                xrayImageUrl = "https://i.ibb.co/spXVZh3J/Whats-App-Image-2025-12-28-at-23-10-31.jpg",
                aiResult = """
                    Classification: Normal
                    Confidence: 95.5%
                    
                    Analysis Details:
                    - No signs of pneumonia detected
                    - Lung fields appear clear
                    - Heart size within normal limits
                    - No pleural effusion observed
                    - No visible fractures or lesions
                """.trimIndent(),
                aiConfidence = 95.5f,
                aiClassification = "Normal",
                doctorSummary = """
                    After reviewing the chest X-ray and AI analysis, I confirm that the radiograph appears normal. The patient's lung fields are clear bilaterally with no evidence of consolidation, infiltrates, or masses. The heart size and mediastinal contours are within normal limits. No pleural effusion or pneumothorax is identified.
                    
                    Recommendation: No immediate treatment required. Continue with routine check-ups. Advise patient to maintain healthy lifestyle and report any respiratory symptoms.
                """.trimIndent(),
                uploadedAt = System.currentTimeMillis() - 86400000 * 7 // 7 days ago
            ),
            Report(
                id = "report_2",
                patientId = patientId,
                patientName = getPatientName(patientId),
                doctorId = "doctor_1",
                doctorName = "Dr. Sarah Johnson",
                xrayImageUrl = "https://i.ibb.co/spXVZh3J/Whats-App-Image-2025-12-28-at-23-10-31.jpg",
                aiResult = """
                    Classification: Pneumonia
                    Confidence: 87.3%
                    
                    Analysis Details:
                    - Possible infiltrates detected in right lower lobe
                    - Increased opacity in lung bases
                    - Suggestion of consolidation
                    - Cardiac silhouette normal
                    - No pleural effusion detected
                """.trimIndent(),
                aiConfidence = 87.3f,
                aiClassification = "Pneumonia",
                doctorSummary = """
                    The X-ray shows findings suggestive of right lower lobe pneumonia. There is increased opacity and possible consolidation in the right lung base. The AI analysis correctly identified potential pneumonia patterns.
                    
                    Recommendation: Start antibiotic therapy (Amoxicillin 500mg TID for 7 days). Order complete blood count and CRP. Follow-up chest X-ray in 2 weeks. Patient should rest and maintain adequate hydration. Return immediately if symptoms worsen.
                """.trimIndent(),
                uploadedAt = System.currentTimeMillis() - 86400000 * 30 // 30 days ago
            ),
            Report(
                id = "report_3",
                patientId = patientId,
                patientName = getPatientName(patientId),
                doctorId = "doctor_2",
                doctorName = "Dr. Michael Chen",
                xrayImageUrl = "https://i.ibb.co/spXVZh3J/Whats-App-Image-2025-12-28-at-23-10-31.jpg",
                aiResult = """
                    Classification: Normal
                    Confidence: 92.1%
                    
                    Analysis Details:
                    - Clear lung fields bilaterally
                    - No focal consolidation
                    - Normal cardiac silhouette
                    - Costophrenic angles sharp
                    - No suspicious masses detected
                """.trimIndent(),
                aiConfidence = 92.1f,
                aiClassification = "Normal",
                doctorSummary = """
                    Follow-up X-ray shows complete resolution of previously noted pneumonia. The lungs are now clear with no residual infiltrates or consolidation. Excellent response to treatment.
                    
                    Recommendation: Treatment completed successfully. Patient can return to normal activities. Continue preventive measures and maintain good respiratory hygiene. Schedule routine annual check-up.
                """.trimIndent(),
                uploadedAt = System.currentTimeMillis() - 86400000 * 14 // 14 days ago
            ),
            Report(
                id = "report_4",
                patientId = patientId,
                patientName = getPatientName(patientId),
                doctorId = "doctor_1",
                doctorName = "Dr. Sarah Johnson",
                xrayImageUrl = "https://i.ibb.co/spXVZh3J/Whats-App-Image-2025-12-28-at-23-10-31.jpg",
                aiResult = """
                    Classification: Normal
                    Confidence: 96.8%
                    
                    Analysis Details:
                    - Excellent image quality
                    - Normal pulmonary vasculature
                    - Clear lung parenchyma
                    - No abnormal densities
                    - Diaphragm position normal
                """.trimIndent(),
                aiConfidence = 96.8f,
                aiClassification = "Normal",
                doctorSummary = """
                    Routine chest X-ray as part of annual health screening. All findings within normal limits. No acute cardiopulmonary abnormalities detected.
                    
                    Recommendation: Continue annual screenings. Maintain healthy lifestyle with regular exercise and balanced diet. No specific medical intervention required at this time.
                """.trimIndent(),
                uploadedAt = System.currentTimeMillis() - 86400000 * 90 // 90 days ago
            )
        )
    }

    private fun getPatientName(patientId: String): String {
        return when (patientId) {
            "patient_1" -> "John Doe"
            "patient_2" -> "Sarah Smith"
            "patient_3" -> "Michael Johnson"
            "patient_4" -> "Emily Davis"
            "patient_5" -> "Robert Wilson"
            else -> "Unknown Patient"
        }
    }

    // ============================================
    // DUMMY DOCTOR INFO
    // ============================================

    fun getDummyDoctorInfo(): Map<String, String> {
        return mapOf(
            "name" to "Dr. Sarah Johnson",
            "specialization" to "Radiology",
            "licenseNumber" to "RAD-12345",
            "experience" to "15 years"
        )
    }

    // ============================================
    // REPORT COUNTS BY PATIENT
    // ============================================

    fun getReportCount(patientId: String): Int {
        return when (patientId) {
            "patient_1" -> 4
            "patient_2" -> 2
            "patient_3" -> 3
            "patient_4" -> 1
            "patient_5" -> 2
            else -> 0
        }
    }
}*/
