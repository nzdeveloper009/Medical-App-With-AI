package com.android.shared.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Patient(
    val id: String = "",
    val userId: String = "",
    val age: Int = 0,
    val gender: String = "",
    val bloodGroup: String = ""
) : Parcelable