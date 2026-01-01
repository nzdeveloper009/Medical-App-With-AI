package com.android.doctor.domain.model

import com.android.shared.data.model.Patient
import com.android.shared.data.model.User

data class PatientWithUser(
    val user: User,
    val patient: Patient? = null,
    val reportsCount: Int = 0
)
