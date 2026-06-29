package com.example.pokedex_mkp.hardware

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.pokedex_mkp.data.CaptureMetadata
import java.io.File
import kotlin.coroutines.resume
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

@Composable
actual fun rememberCaptureHardware(): CaptureHardware {
    val context = LocalContext.current //acesso ao android
    val scope = rememberCoroutineScope()
    var pendingResult by remember { mutableStateOf<CompletableDeferred<HardwareCaptureResult>?>(null) }
    var pendingPhoto by remember { mutableStateOf<PhotoFile?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture() //abre a camera
    ) { saved ->
        val result = pendingResult
        val photo = pendingPhoto

        if (!saved || result == null || photo == null) {
            result?.complete(HardwareCaptureResult.Error("A foto nao foi salva. Tente capturar novamente."))
            pendingResult = null
            pendingPhoto = null
            return@rememberLauncherForActivityResult
        }

        scope.launch {
            val location = currentLocation(context)//verifica se tem localizacao
            if (location == null) {
                result.complete(HardwareCaptureResult.Error("Nao foi possivel obter a localizacao atual."))
            } else {
                result.complete(
                    HardwareCaptureResult.Success(
                        CaptureMetadata( //cria o resultado
                            latitude = location.latitude,
                            longitude = location.longitude,
                            photoPath = photo.path
                        )
                    )
                )
            }

            pendingResult = null
            pendingPhoto = null
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult( //pede permissao do android
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->

        //verifica se teve permissao
        val hasCamera = permissions[Manifest.permission.CAMERA] == true || hasPermission(context, Manifest.permission.CAMERA)
        val hasLocation = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
            hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

        if (!hasCamera || !hasLocation) {
            pendingResult?.complete(
                HardwareCaptureResult.PermissionDenied(
                    "Permita camera e localizacao para capturar o Pokemon com foto e GPS."
                )
            )
            pendingResult = null
            pendingPhoto = null
            return@rememberLauncherForActivityResult
        }

        val photo = createPhotoFile(context) //cria o arquivo da foto e abre a camera
        pendingPhoto = photo
        cameraLauncher.launch(photo.uri)
    }

    return remember {
        object : CaptureHardware {
            override suspend fun capture(): HardwareCaptureResult {
                val result = CompletableDeferred<HardwareCaptureResult>()
                pendingResult = result

                if (hasCameraAndLocationPermissions(context)) {
                    val photo = createPhotoFile(context)
                    pendingPhoto = photo
                    cameraLauncher.launch(photo.uri)
                } else {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.CAMERA,
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }

                return result.await()
            }
        }
    }
}

private data class PhotoFile(
    val uri: Uri,
    val path: String
)

private fun hasCameraAndLocationPermissions(context: Context): Boolean {
    val hasCamera = hasPermission(context, Manifest.permission.CAMERA)
    val hasLocation = hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
        hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)

    return hasCamera && hasLocation
}

private fun hasPermission(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

private fun createPhotoFile(context: Context): PhotoFile {
    val directory = File(context.filesDir, "pokemon_captures").apply { mkdirs() }
    val file = File.createTempFile("capture_", ".jpg", directory)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    return PhotoFile(uri = uri, path = file.absolutePath)
}

private suspend fun currentLocation(context: Context): Location? {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val provider = when {
        //primeiro ele tenta gps depois rede, caso contrario retorna nulo
        locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
        else -> return null
    }

    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
        return locationManager.getLastKnownLocation(provider)
    }

    return suspendCancellableCoroutine { continuation ->
        locationManager.getCurrentLocation(
            provider,
            null,
            ContextCompat.getMainExecutor(context)
        ) { location ->
            continuation.resume(location)
        }
    }
}
