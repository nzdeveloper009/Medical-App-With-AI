package com.android.shared.navigation

object Routes {
    // Base URI
    private const val BASE_URI = "medicalapp"

    // Deep Link URIs
    const val LOGIN = "$BASE_URI://login"

    const val ADMIN_DASHBOARD = "$BASE_URI://admin/dashboard"
    const val ADMIN_ADD_USER = "$BASE_URI://admin/add_user"
    const val ADMIN_USER_LIST = "$BASE_URI://admin/user_list"

    const val DOCTOR_DASHBOARD = "$BASE_URI://doctor/dashboard"
    const val DOCTOR_PATIENT_LIST = "$BASE_URI://doctor/patients"
    const val DOCTOR_UPLOAD_REPORT = "$BASE_URI://doctor/upload_report"

    const val PATIENT_DASHBOARD = "$BASE_URI://patient/dashboard"
    const val PATIENT_REPORT_LIST = "$BASE_URI://patient/reports"
    const val PATIENT_REPORT_DETAIL = "$BASE_URI://patient/report"

    // Helper functions to build URIs with parameters
    fun addUser(userType: String) = "$ADMIN_ADD_USER?userType=$userType"
    fun userList(userType: String) = "$ADMIN_USER_LIST?userType=$userType"
    fun uploadReport(patientId: String) = "$DOCTOR_UPLOAD_REPORT?patientId=$patientId"
    fun reportDetail(reportId: String) = "$PATIENT_REPORT_DETAIL?reportId=$reportId"
}