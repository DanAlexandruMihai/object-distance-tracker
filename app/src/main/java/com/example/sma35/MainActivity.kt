package com.example.sma35

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var viewFinder: PreviewView
    private lateinit var overlayView: OverlayView
    private lateinit var textInfo: TextView
    private lateinit var cameraExecutor: ExecutorService

    private lateinit var orientationSensor: OrientationSensor
    private lateinit var objectAnalyzer: ObjectDetectionAnalyzer

    private var currentPitch = 0
    private var currentRoll = 0
    private var currentYaw = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewFinder = findViewById(R.id.viewFinder)
        overlayView = findViewById(R.id.overlayView)
        textInfo = findViewById(R.id.textInfo)
        cameraExecutor = Executors.newSingleThreadExecutor()

        //Initializing the orientation sensor
        orientationSensor = OrientationSensor(this) { pitch, roll, yaw ->
            currentPitch = pitch
            currentRoll = roll
            currentYaw = yaw
        }

        //Parsing the touch event
        viewFinder.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN && ::objectAnalyzer.isInitialized) {
                objectAnalyzer.setTarget(event.x, event.y)
            }
            true
        }

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS)
        }
    }

    override fun onResume() {
        super.onResume()
        orientationSensor.start()
    }

    override fun onPause() {
        super.onPause()
        orientationSensor.stop()
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(viewFinder.surfaceProvider)
            }

            // Initialize the object analyzer
            objectAnalyzer = ObjectDetectionAnalyzer(
                viewFinder = viewFinder,
                onObjectFound = { distance, position, scaledBox ->
                    runOnUiThread {
                        textInfo.visibility = View.VISIBLE
                        textInfo.text = """
                            Distance estimates: %.1f
                            Orientation:
                            Pitch: %d° | Roll: %d° | Yaw: %d°
                        """.trimIndent().format(distance, currentPitch, currentRoll, currentYaw)
                        overlayView.updateBox(scaledBox)
                    }
                },
                onObjectLost = {
                    runOnUiThread {
                        textInfo.visibility = View.INVISIBLE
                        overlayView.updateBox(null)
                    }
                }
            )

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, objectAnalyzer)
                }

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalyzer)
            } catch (exc: Exception) { }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (allPermissionsGranted()) startCamera()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }

    companion object {
        private const val REQUEST_CODE_PERMISSIONS = 10
        private val REQUIRED_PERMISSIONS = arrayOf(Manifest.permission.CAMERA)
    }
}