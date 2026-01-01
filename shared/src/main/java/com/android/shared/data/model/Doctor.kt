package com.android.shared.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Doctor(
    val id: String = "",
    val userId: String = "",
    val specialization: String = "",
    val licenseNumber: String = ""
) : Parcelable
