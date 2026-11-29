package com.example.ufa.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.os.Looper
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ufa.data.LocationTracker
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.sqrt

// Runs start() on resume and stop() on pause (and when the screen closes)
@Composable
private fun WhileResumed(key: Any? = Unit, start: () -> Unit, stop: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, key) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> start()
                Lifecycle.Event.ON_PAUSE -> stop()
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            stop()
        }
    }
}

fun Context.hasStepDetector(): Boolean =
    (getSystemService(Context.SENSOR_SERVICE) as SensorManager)
        .getDefaultSensor(Sensor.TYPE_STEP_DETECTOR) != null

// ---------- 1. Heading: which way the phone points (0° = North, 90° = East) ----------
@Composable
fun rememberHeading(): State<Float?> {
    val context = LocalContext.current
    val heading = remember { mutableStateOf<Float?>(null) }
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }   // gyroscope-based

    val listener = remember {
        object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientation = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientation)
                // orientation[0] = azimuth in radians (-π..π) → degrees 0..360
                val degrees = Math.toDegrees(orientation[0].toDouble()).toFloat()
                heading.value = (degrees + 360f) % 360f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
    }

    WhileResumed(
        start = { sensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) } },
        stop = { sensorManager.unregisterListener(listener) }
    )
    return heading
}

// ---------- 2. Steps: step sensor if allowed, otherwise accelerometer peaks ----------
@Composable
fun rememberSteps(canUseStepDetector: Boolean): State<Int> {
    val context = LocalContext.current
    val steps = remember { mutableIntStateOf(0) }
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val stepDetector = remember { sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR) }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val useDetector = canUseStepDetector && stepDetector != null

    val listener = remember(useDetector) {
        object : SensorEventListener {
            private var lastStepMs = 0L
            private var aboveThreshold = false

            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_STEP_DETECTOR) {
                    steps.intValue += 1          // the sensor did the work: 1 event = 1 step
                    return
                }
                // Accelerometer: total acceleration. Standing still ≈ 9.8 m/s² (gravity).
                // Each step makes it jump above ~12 and fall back.
                val (x, y, z) = event.values
                val magnitude = sqrt(x * x + y * y + z * z)
                val nowMs = event.timestamp / 1_000_000
                if (!aboveThreshold && magnitude > 12f && nowMs - lastStepMs > 300) {
                    steps.intValue += 1
                    lastStepMs = nowMs
                    aboveThreshold = true
                } else if (magnitude < 10.5f) {
                    aboveThreshold = false       // back down: ready for the next step
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
    }

    WhileResumed(
        key = useDetector,
        start = {
            val sensor = if (useDetector) stepDetector else accelerometer
            sensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_GAME) }
        },
        stop = { sensorManager.unregisterListener(listener) }
    )
    return steps
}

// ---------- 3. Live GPS: start from the known position, then update while walking ----------
@SuppressLint("MissingPermission")   // checked with LocationTracker.hasPermission()
@Composable
fun rememberLiveLocation(): State<Location?> {
    val context = LocalContext.current

    // Start with the position we already have from Home (Step 9), so the screen isn't empty
    val location = remember {
        mutableStateOf(
            LocationTracker.location.value?.let { known ->
                Location("cached").apply {
                    latitude = known.latitude
                    longitude = known.longitude
                }
            }
        )
    }

    val client = remember { LocationServices.getFusedLocationProviderClient(context) }
    val request = remember {
        LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2_000L).build()   // every ~2 s
    }
    val callback = remember {
        object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location.value = it }
            }
        }
    }

    WhileResumed(
        start = {
            if (LocationTracker.hasPermission(context)) {
                // 1. Last known position right away
                client.lastLocation.addOnSuccessListener { last ->
                    if (last != null) location.value = last
                }
                // 2. Then live updates while the screen is open
                client.requestLocationUpdates(request, callback, Looper.getMainLooper())
            }
        },
        stop = { client.removeLocationUpdates(callback) }
    )
    return location
}