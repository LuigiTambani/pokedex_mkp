package com.example.pokedex_mkp.hardware

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.pokedex_mkp.data.CaptureMetadata
import kotlin.coroutines.resume
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.AVFoundation.AVAuthorizationStatusAuthorized
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusNotDetermined
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.AVCaptureDevice
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.Foundation.NSError
import platform.Foundation.NSFileManager
import platform.Foundation.NSTemporaryDirectory
import platform.Foundation.NSUUID
import platform.Foundation.writeToFile
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceTypeCamera
import platform.UIKit.UINavigationController
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.darwin.NSObject

@Composable
actual fun rememberCaptureHardware(): CaptureHardware {
    return remember {
        object : CaptureHardware {
            override suspend fun capture(): HardwareCaptureResult {
                val hasCameraPermission = requestCameraPermission() //pede permissao da camera
                if (!hasCameraPermission) {
                    return HardwareCaptureResult.PermissionDenied(
                        "Permita camera para capturar o Pokemon com foto."
                    )
                }

                val hasLocationPermission = requestLocationPermission() //pede permissao da localizacao
                if (!hasLocationPermission) {
                    return HardwareCaptureResult.PermissionDenied(
                        "Permita localizacao para registrar onde o Pokemon foi capturado."
                    )
                }

                val photoPath = takePhoto() //abre a camera e salva a foto
                    ?: return HardwareCaptureResult.Error("Nao foi possivel capturar a foto no iOS.")

                val location = currentLocation() //busca a localizacao atual
                    ?: return HardwareCaptureResult.Error("Nao foi possivel obter a localizacao atual no iOS.")

                return HardwareCaptureResult.Success(
                    CaptureMetadata( //cria o resultado final
                        latitude = location.coordinate.latitude,
                        longitude = location.coordinate.longitude,
                        photoPath = photoPath
                    )
                )
            }
        }
    }
}

private suspend fun requestCameraPermission(): Boolean {
    //verifica se a camera ja foi liberada
    return when (AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)) {
        AVAuthorizationStatusAuthorized -> true
        AVAuthorizationStatusDenied,
        AVAuthorizationStatusRestricted -> false
        AVAuthorizationStatusNotDetermined -> suspendCancellableCoroutine { continuation ->
            //se ainda nao pediu, pede agora
            AVCaptureDevice.requestAccessForMediaType(AVMediaTypeVideo) { allowed ->
                continuation.resume(allowed)
            }
        }
        else -> false
    }
}

private suspend fun requestLocationPermission(): Boolean {
    val manager = CLLocationManager()
    val status = CLLocationManager.authorizationStatus()

    //verifica se a localizacao ja foi liberada
    if (status == kCLAuthorizationStatusAuthorizedAlways ||
        status == kCLAuthorizationStatusAuthorizedWhenInUse
    ) {
        return true
    }

    return suspendCancellableCoroutine { continuation ->
        val delegate = LocationPermissionDelegate(continuation)
        manager.delegate = delegate
        //se ainda nao pediu, pede permissao de localizacao
        manager.requestWhenInUseAuthorization()
    }
}

private suspend fun currentLocation(): CLLocation? {
    return suspendCancellableCoroutine { continuation ->
        val manager = CLLocationManager()
        val delegate = CurrentLocationDelegate(continuation)

        manager.delegate = delegate
        //pede a localizacao atual do iphone
        manager.requestLocation()
    }
}

private suspend fun takePhoto(): String? {
    //verifica se o aparelho tem camera disponivel
    if (!UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceTypeCamera)) {
        return null
    }

    val presenter = topViewController() ?: return null

    return suspendCancellableCoroutine { continuation ->
        val picker = UIImagePickerController()
        val delegate = CameraDelegate(
            onImage = { image ->
                picker.dismissViewControllerAnimated(true, completion = null)
                //salva a imagem e devolve o caminho do arquivo
                continuation.resume(saveImage(image))
            },
            onCancel = {
                picker.dismissViewControllerAnimated(true, completion = null)
                continuation.resume(null)
            }
        )

        picker.sourceType = UIImagePickerControllerSourceTypeCamera
        picker.delegate = delegate
        //abre a camera nativa do ios
        presenter.presentViewController(picker, animated = true, completion = null)
    }
}

private fun saveImage(image: UIImage): String? {
    //transforma a foto em jpg
    val data = UIImageJPEGRepresentation(image, 0.9) ?: return null
    val directory = "${NSTemporaryDirectory()}pokemon_captures"

    NSFileManager.defaultManager.createDirectoryAtPath(
        directory,
        withIntermediateDirectories = true,
        attributes = null,
        error = null
    )

    val path = "$directory/capture_${NSUUID().UUIDString}.jpg"
    //salva a foto no armazenamento do app
    val saved = data.writeToFile(path, atomically = true)

    return if (saved) path else null
}

private fun topViewController(): UIViewController? {
    //pega a tela atual para conseguir abrir a camera por cima
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController

    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }

    return controller
}

private class LocationPermissionDelegate(
    private val continuation: kotlinx.coroutines.CancellableContinuation<Boolean>
) : NSObject(), CLLocationManagerDelegateProtocol {

    override fun locationManager(
        manager: CLLocationManager,
        didChangeAuthorizationStatus: CLAuthorizationStatus
    ) {
        val allowed = didChangeAuthorizationStatus == kCLAuthorizationStatusAuthorizedAlways ||
            didChangeAuthorizationStatus == kCLAuthorizationStatusAuthorizedWhenInUse

        //devolve se o usuario permitiu ou nao
        continuation.resume(allowed)
        manager.delegate = null
    }
}

private class CurrentLocationDelegate(
    private val continuation: kotlinx.coroutines.CancellableContinuation<CLLocation?>
) : NSObject(), CLLocationManagerDelegateProtocol {

    override fun locationManager(
        manager: CLLocationManager,
        didUpdateLocations: List<*>
    ) {
        //pega a ultima localizacao recebida
        continuation.resume(didUpdateLocations.lastOrNull() as? CLLocation)
        manager.delegate = null
    }

    override fun locationManager(
        manager: CLLocationManager,
        didFailWithError: NSError
    ) {
        //se deu erro, devolve nulo
        continuation.resume(null)
        manager.delegate = null
    }
}

private class CameraDelegate(
    private val onImage: (UIImage) -> Unit,
    private val onCancel: () -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    @OptIn(ExperimentalForeignApi::class)
    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        //pega a foto tirada pelo usuario
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage

        if (image == null) {
            onCancel()
        } else {
            onImage(image)
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        //se cancelar, nao salva nada
        onCancel()
    }
}
