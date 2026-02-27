package com.example.sma35

import android.graphics.RectF
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.objects.ObjectDetection
import com.google.mlkit.vision.objects.defaults.ObjectDetectorOptions

// This class is used to detect the object in the frame
class ObjectDetectionAnalyzer(
    private val viewFinder: PreviewView,
    private val onObjectFound: (Float, String, RectF) -> Unit,
    private val onObjectLost: () -> Unit
) : ImageAnalysis.Analyzer {

    private val options = ObjectDetectorOptions.Builder()
        .setDetectorMode(ObjectDetectorOptions.STREAM_MODE)
        .enableMultipleObjects()
        .build()
    private val objectDetector = ObjectDetection.getClient(options)

    private var trackedObjectId: Int? = null


    private var touchX = -1f
    private var touchY = -1f
    private var userTappedScreen = false


    fun setTarget(x: Float, y: Float) {
        touchX = x
        touchY = y
        userTappedScreen = true
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            objectDetector.process(image)
                .addOnSuccessListener { detectedObjects ->
                    val isPortrait = imageProxy.imageInfo.rotationDegrees == 90 || imageProxy.imageInfo.rotationDegrees == 270
                    val actualImageWidth = if (isPortrait) image.height.toFloat() else image.width.toFloat()
                    val actualImageHeight = if (isPortrait) image.width.toFloat() else image.height.toFloat()

                    val scaleX = viewFinder.width.toFloat() / actualImageWidth
                    val scaleY = viewFinder.height.toFloat() / actualImageHeight

                    // Check if a new object is being tracked
                    if (userTappedScreen) {
                        userTappedScreen = false
                        var found = false
                        for (obj in detectedObjects) {
                            val touchImgX = touchX / scaleX
                            val touchImgY = touchY / scaleY
                            if (obj.boundingBox.contains(touchImgX.toInt(), touchImgY.toInt())) {
                                trackedObjectId = obj.trackingId
                                found = true
                                break
                            }
                        }
                        if (!found) trackedObjectId = null
                    }

                    // Verify if the tracked object is still in the frame
                    val targetObj = if (trackedObjectId != null) {
                        detectedObjects.find { it.trackingId == trackedObjectId }
                    } else null

                    if (targetObj != null) {
                        val boundingBox = targetObj.boundingBox
                        val scaledBox = RectF(
                            boundingBox.left * scaleX, boundingBox.top * scaleY,
                            boundingBox.right * scaleX, boundingBox.bottom * scaleY
                        )

                        val distanceEstimates = 15000f / boundingBox.width().toFloat()

                        val centerX = scaledBox.centerX()
                        val screenWidth = viewFinder.width.toFloat()
                        val position = when {
                            centerX < screenWidth / 3 -> "Left"
                            centerX > (2 * screenWidth) / 3 -> "Right"
                            else -> "Central"
                        }

                        onObjectFound(distanceEstimates, position, scaledBox)
                    } else {
                        onObjectLost()
                    }
                }
                .addOnCompleteListener { imageProxy.close() }
        } else {
            imageProxy.close()
        }
    }
}