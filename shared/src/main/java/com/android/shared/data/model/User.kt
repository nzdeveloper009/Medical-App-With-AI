package com.android.shared.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "",
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable