package com.dawid.frontend.global.views.form

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController

/**
 * Komponent logiczny, który nasłuchuje na sukces lub błąd w ViewModelu.
 */
@Composable
fun FormEffectHandler(
    isSuccess: Boolean,
    error: String?,
    navController: NavController,
    successRoute: String,
    snackbarHostState: SnackbarHostState,
    ignoreErrorMsg: String? = null
) {
    // Obsługa nawigacji po sukcesie
    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            navController.navigate(successRoute) {
                popUpTo(successRoute) { inclusive = true }
            }
        }
    }

    // Obsługa wyświetlania błędów w Snackbarze
    LaunchedEffect(error) {
        if (error != null && error != ignoreErrorMsg) {
            snackbarHostState.showSnackbar(
                message = error,
                withDismissAction = true,
                duration = SnackbarDuration.Short
            )
        }
    }
}