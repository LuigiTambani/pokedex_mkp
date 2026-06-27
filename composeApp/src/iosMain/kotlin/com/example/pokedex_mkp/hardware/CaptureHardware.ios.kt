package com.example.pokedex_mkp.hardware

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVCaptureDevice
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse

@Composable
actual fun rememberCaptureHardware(): CaptureHardware {
    return remember {
        object : CaptureHardware {
            override suspend fun capture(): HardwareCaptureResult {
                val cameraAllowed = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo) ==
                    AVAuthorizationStatusAuthorized

                val locationStatus = CLLocationManager.authorizationStatus()
                val locationAllowed = locationStatus == kCLAuthorizationStatusAuthorizedAlways ||
                    locationStatus == kCLAuthorizationStatusAuthorizedWhenInUse

                return if (!cameraAllowed || !locationAllowed) {
                    HardwareCaptureResult.PermissionDenied(
                        "No iOS, permita camera e localizacao nos ajustes do aplicativo."
                    )
                } else {
                    HardwareCaptureResult.Error(
                        "Captura visual da camera no iOS deve ser finalizada com UIImagePickerController."
                    )
                }
            }
        }
    }
}
