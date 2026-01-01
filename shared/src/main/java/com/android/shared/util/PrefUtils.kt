package com.android.shared.util

import android.content.SharedPreferences
import androidx.core.content.edit
import com.android.shared.util.Constants.DEF_LANG_SEL
import com.android.shared.util.Constants.LOCALE

class PrefUtils(private val sharedPreferences: SharedPreferences) {

    var defLanguageDetected
        get() = sharedPreferences.getBoolean(DEF_LANG_SEL, false)
        set(value) = sharedPreferences.edit {
            putBoolean(DEF_LANG_SEL, value)
        }

    var getLocale
        get() = sharedPreferences.getString(LOCALE, "en")
        set(value) = sharedPreferences.edit {
            putString(LOCALE, value)
        }

}