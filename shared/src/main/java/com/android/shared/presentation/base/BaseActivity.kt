package com.android.shared.presentation.base

import android.content.Context
import android.content.res.Resources
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.viewbinding.ViewBinding
import com.android.shared.util.Constants.DEFAULT_LANGUAGE
import com.android.shared.util.LanguageContextWrapper
import com.android.shared.util.PrefUtils
import com.android.shared.util.languagesList
import com.google.android.material.color.DynamicColors
import org.koin.android.ext.android.inject
import java.util.Locale

abstract class BaseActivity<B : ViewBinding>(private val bindingFactory: (LayoutInflater) -> B) : AppCompatActivity() {

    protected val binding by lazy { bindingFactory(layoutInflater) }

//    private val prefUtils: PrefUtils by inject()


    protected var includeTopPadding = false
    protected var includeBottomPadding = true
    protected var enableKeyboardInsets = false
    protected var isLightStatusBars = true

    var statusBarHeight = 0
    var navigationBarHeight = 0


    override fun onCreate(savedInstanceState: Bundle?) {
        onPreCreated()
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContentView(binding.root)
        setPadding()
        onCreated()
        observeData()

       /* ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }*/

        getData()

        initViews()

        setClickListeners()

        setObservers()

        getObservableData()

    }

    open fun onPreCreated() {}
    open fun observeData() {}

    open fun getData() {}
    open fun initViews() {}
    open fun setClickListeners() {}
    open fun setObservers() {}
    open fun getObservableData() {}

//    override fun attachBaseContext(newBase: Context?) {
//        if (!prefUtils.defLanguageDetected) {
//            prefUtils.defLanguageDetected = true
//            setDeviceLanguage()
//        }
//
//        if (newBase != null) {
//            val code = prefUtils.getLocale ?: DEFAULT_LANGUAGE
//            val locale = Locale.forLanguageTag(code)
//            super.attachBaseContext(LanguageContextWrapper.Companion.wrap(newBase, locale))
//        }

//    }

    private fun setDeviceLanguage() {
//        try {
//            val locale = Resources.getSystem().configuration.locales[0]
//            val deviceLang = locale.language
//            val normalized = normalizeLanguageCode(deviceLang)
//            // Check if your supported list contains the device language
//            val supportedCodes = languagesList().map { it.code }
//
//            prefUtils.getLocale = if (supportedCodes.contains(normalized)) {
//                normalized
//            } else {
//                DEFAULT_LANGUAGE
//            }
//        } catch (_: Exception) {
//            prefUtils.getLocale = DEFAULT_LANGUAGE
//        }
    }

    private fun normalizeLanguageCode(code: String): String {
        return when (val lower = code.lowercase()) {
            // Normalize common legacy/ISO differences
            "id" -> "in" // Indonesian (Android sometimes returns "id")
            //"iw" -> "he" // Hebrew (legacy code)
            //"ji" -> "yi"  // Yiddish (legacy code)
            else -> lower
        }
    }


    private fun setPadding() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = isLightStatusBars
            }

            when (enableKeyboardInsets) {
                true -> setPaddingKeyboard(v, insets)
                false -> setPaddingNormal(v, insets)
            }
            WindowInsetsCompat.CONSUMED
        }
    }


    private fun setPaddingNormal(v: View, insets: WindowInsetsCompat) {
        val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())

        if (bars.top != 0) {
            statusBarHeight = bars.top
        }
        if (bars.bottom != 0) {
            navigationBarHeight = bars.bottom
        }

        val topPadding = if (includeTopPadding) bars.top else 0
        val bottomPadding = if (includeBottomPadding) bars.bottom else 0

        v.updatePadding(
            left = bars.left,
            top = topPadding,
            right = bars.right,
            bottom = bottomPadding
        )
    }

    private fun setPaddingKeyboard(v: View, insets: WindowInsetsCompat) {
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
        val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())

        if (systemBars.top != 0) {
            statusBarHeight = systemBars.top
        }

        if (systemBars.bottom != 0) {
            navigationBarHeight = systemBars.bottom
        }

        // Use the maximum of nav bar or IME for bottom padding
        val topPadding = if (includeTopPadding) maxOf(systemBars.top, cutout.top, statusBarHeight) else 0
        val bottomPadding = if (includeBottomPadding) maxOf(systemBars.bottom, imeInsets.bottom) else 0

        v.updatePadding(
            left = systemBars.left,
            top = topPadding,
            right = systemBars.right,
            bottom = bottomPadding
        )
    }

    protected open fun installSplashTheme() {
        Log.d(TAG, "installSplashTheme: installed")
//        installSplashScreen()
    }


    protected open fun enableMaterialDynamicTheme() {
        Log.d(TAG, "enableMaterialDynamicTheme: enabling")
        DynamicColors.applyToActivityIfAvailable(this)
    }

    /**
     * @param type
     *     0: Show SystemBars
     *     1: Hide SystemBars
     *     2: Hide StatusBars
     *     3: Hide NavigationBars
     */

    protected open fun hideStatusBar(type: Int) {
        Log.d(TAG, "hideStatusBar: Showing/Hiding: Type: $type")
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = when (type) {
                0 -> WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                else -> WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            when (type) {
                0 -> show(WindowInsetsCompat.Type.systemBars())
                1 -> hide(WindowInsetsCompat.Type.systemBars())
                2 -> hide(WindowInsetsCompat.Type.statusBars())
                3 -> hide(WindowInsetsCompat.Type.navigationBars())
                else -> hide(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    abstract fun onCreated()

}

private const val TAG = "BaseActivity"