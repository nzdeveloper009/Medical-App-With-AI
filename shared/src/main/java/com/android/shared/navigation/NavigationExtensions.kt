package com.android.shared.navigation

import androidx.core.net.toUri
import androidx.fragment.app.Fragment
import androidx.navigation.NavDeepLinkRequest
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController

fun Fragment.navigateToDeepLink(uri: String, clearBackStack: Boolean = false) {
    val navController = findNavController()
    val request = NavDeepLinkRequest.Builder.fromUri(uri.toUri()).build()

    val navOptions = if (clearBackStack) {
        NavOptions.Builder()
            .setPopUpTo(navController.graph.startDestinationId, true)
            .build()
    } else null

    try {
        navController.navigate(request, navOptions)
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

fun Fragment.navigateToLogin() {
    navigateToDeepLink(Routes.LOGIN, clearBackStack = true)
}

fun Fragment.navigateToDashboard(role: String) {
    val uri = when (role) {
        "ADMIN" -> Routes.ADMIN_DASHBOARD
        "DOCTOR" -> Routes.DOCTOR_DASHBOARD
        "PATIENT" -> Routes.PATIENT_DASHBOARD
        else -> return
    }
    navigateToDeepLink(uri, clearBackStack = true)
}