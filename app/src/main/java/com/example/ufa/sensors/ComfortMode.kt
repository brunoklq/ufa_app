package com.example.ufa.sensors

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ufa.R
import kotlin.math.ln
import kotlin.math.roundToInt

// Shared Comfort mode state: on/off switch (saved) + latest readings (for the Profile screen)
object ComfortPrefs {
    private const val PREFS = "ufa_settings"
    private const val KEY_ENABLED = "comfort_mode"
    private var loaded = false

    var enabled by mutableStateOf(true)
        private set
    var lux by mutableStateOf<Float?>(null)
        internal set
    var brightness by mutableStateOf<Float?>(null)
        internal set

    fun load(context: Context) {
        if (loaded) return
        enabled = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true)
        loaded = true
    }

    fun setEnabled(context: Context, value: Boolean) {
        enabled = value
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit { putBoolean(KEY_ENABLED, value) }
    }
}

// Wrap a screen with this: auto brightness (light sensor) + pocket lock (proximity + light)
@Composable
fun ComfortModeHost(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    remember { ComfortPrefs.load(context) }

    val enabled = ComfortPrefs.enabled
    var isNear by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, enabled) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)          // may be null
        val proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)  // may be null

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        val lux = event.values[0]
                        val level = brightnessFor(lux)
                        ComfortPrefs.lux = lux
                        ComfortPrefs.brightness = level
                        activity?.setScreenBrightness(level)
                    }
                    // Most proximity sensors report 0 = near, max range = far
                    Sensor.TYPE_PROXIMITY ->
                        isNear = event.values[0] < event.sensor.maximumRange
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun start() {
            if (!enabled) return
            lightSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
            proximitySensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL) }
        }

        fun stop() {
            sensorManager.unregisterListener(listener)      // saves battery
            activity?.setScreenBrightness(null)             // give control back to the system
            isNear = false
        }

        // Sensors only run while the screen is visible (onResume → onPause)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> start()
                Lifecycle.Event.ON_PAUSE -> stop()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            stop()
        }
    }

    // Pocket lock = covered AND dark (a hand passing over the screen in a lit room won't trigger it)
    val pocketLocked = enabled && isNear && (ComfortPrefs.lux ?: 0f) < 10f

    Box(Modifier.fillMaxSize()) {
        content()

        if (pocketLocked) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.92f))
                    // Swallow every touch so nothing underneath can be pressed
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent().changes.forEach { it.consume() }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_lock), null, tint = Color.White, modifier = Modifier.size(40.dp))
                    Text("Pocket lock", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "The screen is covered, so touches are blocked.\nUncover the phone to continue.",
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// Light (lux) → brightness. Log scale, because our eyes perceive light that way.
// 0 lux (dark) → 15%, ~1000 lux (bright room / cloudy day) → 100%
private fun brightnessFor(lux: Float): Float {
    val level = (ln(lux + 1f) / ln(1001f)).coerceIn(0.15f, 1f)
    return (level * 20).roundToInt() / 20f        // 5% steps, avoids flicker
}

// Changes brightness for THIS app's window only (no special permission needed)
private fun Activity.setScreenBrightness(level: Float?) {
    window.attributes = window.attributes.apply {
        screenBrightness = level ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
    }
}

private fun Context.findActivity(): Activity? {
    var current = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}