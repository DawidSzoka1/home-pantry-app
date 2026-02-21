package com.dawid.frontend.scanner.controller

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dawid.frontend.global.apiTools.ApiProvider
import com.dawid.frontend.global.apiTools.handleApiResponse
import com.dawid.frontend.scanner.service.FindProductResponse
import com.dawid.frontend.scanner.service.ProductService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Scan result states.
 */
sealed class ScanResult {
    object Idle : ScanResult()
    object Scanning : ScanResult()
    data class Found(val product: FindProductResponse) : ScanResult()
    data class NotFound(val barcode: String) : ScanResult()
    data class Error(val message: String, val barcode: String) : ScanResult()
}

/**
 * Scanner UI state.
 */
data class ScannerState(
    val scanResult: ScanResult = ScanResult.Idle,
    val lastScannedBarcode: String? = null,
    val isLoading: Boolean = false
)

/**
 * ViewModel for barcode scanner with product lookup.
 */
class ScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ScannerState())
    val uiState = _uiState.asStateFlow()

    lateinit var getString: ((Int) -> String)

    private val api = ApiProvider.create<ProductService>()

    /**
     * Called when a barcode is detected by the scanner.
     * Looks up the product in the database.
     */
    fun onBarcodeDetected(barcode: String) {
        // Block all scanning until user explicitly resets
        if (_uiState.value.scanResult !is ScanResult.Idle) return
        if (_uiState.value.isLoading) return

        _uiState.value = _uiState.value.copy(
            scanResult = ScanResult.Scanning,
            lastScannedBarcode = barcode,
            isLoading = true
        )

        viewModelScope.launch {
            handleApiResponse(
                call = { api.findByBarcode(barcode) },
                onSuccess = { product ->
                    if (product.product != null) {
                        _uiState.value = _uiState.value.copy(
                            scanResult = ScanResult.Found(product),
                            isLoading = false
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            scanResult = ScanResult.NotFound(barcode),
                            isLoading = false
                        )
                    }
                },
                getString = getString,
                onError = { message ->
                    // Check if it's a 404 (not found) vs other error
                    _uiState.value = _uiState.value.copy(
                        scanResult = ScanResult.NotFound(barcode),
                        isLoading = false
                    )
                },
                onNotFound = {
                    _uiState.value = _uiState.value.copy(
                        scanResult = ScanResult.NotFound(barcode),
                        isLoading = false
                    )
                }
            )
        }
    }

    /**
     * Accept the found product and add to inventory.
     */
    fun acceptProduct(product: FindProductResponse) {
        // TODO: Navigate to add inventory item with pre-filled data
        resetScan()
    }

    /**
     * Reset scanner to idle state.
     */
    fun resetScan() {
        _uiState.value = ScannerState()
    }

    /**
     * Dismiss current scan result and allow re-scanning.
     */
    fun dismissResult() {
        _uiState.value = _uiState.value.copy(
            scanResult = ScanResult.Idle,
            lastScannedBarcode = null
        )
    }
}
