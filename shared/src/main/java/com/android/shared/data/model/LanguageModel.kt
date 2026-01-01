package com.android.shared.data.model

import androidx.annotation.Keep

@Keep
data class LanguageModel (
    var name:String="",
    var localName:String="",
    var code:String=""
)