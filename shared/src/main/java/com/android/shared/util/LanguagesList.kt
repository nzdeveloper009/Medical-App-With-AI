package com.android.shared.util

import com.android.shared.data.model.LanguageModel

fun languagesList(): ArrayList<LanguageModel> {
    return arrayListOf(
        LanguageModel("Afrikaans", "Afrikaans", "af"),
        LanguageModel("Arabic", "عربي", "ar"),
        LanguageModel("Chinese", "汉语", "zh"),
        LanguageModel("Czech", "čeština", "cs"),
        LanguageModel("Danish", "dansk", "da"),
        LanguageModel("Dutch", "Nederlands", "nl"),
        LanguageModel("English", "English", "en"),
        LanguageModel("French", "français", "fr"),
        LanguageModel("German", "Deutsch", "de"),
        LanguageModel("Greek", "ελληνικά", "el"),
        LanguageModel("Hindi", "हिन्दी", "hi"),
        LanguageModel("Indonesian", "Bahasa Indonesia", "in"),
        LanguageModel("Italian", "italiano", "it"),
        LanguageModel("Japanese", "日本語", "ja"),
        LanguageModel("Malay", "məˈlā", "ms"),
        LanguageModel("Korean", "한국인", "ko"),
        LanguageModel("Norwegian", "norsk", "no"),
        LanguageModel("Persian", "فارسی", "fa"),
        LanguageModel("Portuguese", "Português", "pt"),
        LanguageModel("Russian", "російський", "ru"),
        LanguageModel("Spanish", "español", "es"),
        LanguageModel("Thai", "ไทย", "th"),
        LanguageModel("Turkish", "Türk", "tr"),
        LanguageModel("Vietnamese", "Tiếng Việt", "vi")
    )
}