package com.example.pokedex_mkp.hardware

import androidx.compose.runtime.Composable
import com.example.pokedex_mkp.data.CaptureMetadata

sealed interface HardwareCaptureResult {
    data class Success(val metadata: CaptureMetadata) : HardwareCaptureResult
    data class PermissionDenied(val message: String) : HardwareCaptureResult
    data class Error(val message: String) : HardwareCaptureResult
}

interface CaptureHardware {
    suspend fun capture(): HardwareCaptureResult
}

@Composable
expect fun rememberCaptureHardware(): CaptureHardware
