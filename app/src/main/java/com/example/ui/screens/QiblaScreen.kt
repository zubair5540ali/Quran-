package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CityLocation
import com.example.data.NoorayaUserState
import com.example.domain.PrayerCalculator
import com.example.ui.components.CircleGlassBackButton
import com.example.ui.theme.CrimsonRose
import com.example.ui.theme.LocalNoorayaColors
import com.example.ui.theme.NoorayaEmerald
import com.example.ui.theme.NoorayaGold
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(
    userState: NoorayaUserState,
    onBack: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDetectGpsLocation: ((Boolean, String) -> Unit) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    val extra = LocalNoorayaColors.current
    val haptics = LocalHapticFeedback.current
    var showCitySheet by remember { mutableStateOf(false) }

    val qiblaBearing = remember(userState.selectedCity) {
        PrayerCalculator.calculateQiblaBearing(
            userState.selectedCity.latitude,
            userState.selectedCity.longitude
        )
    }
    val distanceKm = remember(userState.selectedCity) {
        PrayerCalculator.calculateDistanceToKaabaKm(
            userState.selectedCity.latitude,
            userState.selectedCity.longitude
        ).roundToInt()
    }

    var sensorAvailable by remember { mutableStateOf(false) }
    var azimuthDeg by remember { mutableFloatStateOf(329f) }
    var manualOffsetDeg by remember { mutableFloatStateOf(329f) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val gravity = FloatArray(3)
        val geomag = FloatArray(3)
        val rotMatrix = FloatArray(9)
        val orientation = FloatArray(3)
        var hasG = false
        var hasM = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                sensorAvailable = true
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = azimuthDeg * 0.82f + deg * 0.18f
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasG = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomag, 0, 3)
                        hasM = true
                    }
                }
                if (hasG && hasM && event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) {
                    if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomag)) {
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = azimuthDeg * 0.82f + deg * 0.18f
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (rotationSensor != null) {
            sm.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null && magSensor != null) {
            sm.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sm?.unregisterListener(listener)
        }
    }

    val effectiveAzimuth = if (sensorAvailable) azimuthDeg else manualOffsetDeg
    val delta = ((qiblaBearing - effectiveAzimuth + 540.0) % 360.0) - 180.0
    val isAligned = kotlin.math.abs(delta) <= 5.0
    val animatedDialRotation by animateFloatAsState(
        targetValue = -effectiveAzimuth,
        animationSpec = spring(),
        label = "compassRotation"
    )

    val instructionText = when {
        isAligned -> "You are facing the Qibla!"
        delta < 0 -> "Turn left ${kotlin.math.abs(delta).roundToInt()}°"
        else -> "Turn right ${delta.roundToInt()}°"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = bottomContentPadding + 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleGlassBackButton(onClick = onBack)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Qibla",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = userState.selectedCity.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { showCitySheet = true },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(extra.goldContainer)
            ) {
                Icon(Icons.Filled.LocationOn, "Select Location", tint = extra.gold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = instructionText,
            style = MaterialTheme.typography.headlineMedium,
            color = if (isAligned) NoorayaEmerald else MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.testTag("qibla_instruction")
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Compass Dial
        Box(
            modifier = Modifier.size(300.dp),
            contentAlignment = Alignment.Center
        ) {
            // Top golden pointer triangle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val outerR = size.minDimension / 2f - 10.dp.toPx()

                // Ambient glow when aligned
                drawCircle(
                    color = (if (isAligned) NoorayaEmerald else extra.gold).copy(alpha = if (isAligned) 0.16f else 0.06f),
                    radius = outerR
                )

                // Top triangle pointer
                val ptr = Path().apply {
                    moveTo(center.x, 4.dp.toPx())
                    lineTo(center.x - 10.dp.toPx(), 20.dp.toPx())
                    lineTo(center.x + 10.dp.toPx(), 20.dp.toPx())
                    close()
                }
                drawPath(ptr, color = if (isAligned) NoorayaEmerald else NoorayaGold)

                rotate(animatedDialRotation, pivot = center) {
                    // Outer ring
                    drawCircle(
                        color = extra.cardBorder,
                        radius = outerR,
                        style = Stroke(width = 2.dp.toPx())
                    )
                    // Tick marks every 5 degrees
                    for (deg in 0 until 360 step 5) {
                        val isMajor = deg % 30 == 0
                        val rad = Math.toRadians((deg - 90).toDouble())
                        val r1 = outerR - if (isMajor) 14.dp.toPx() else 7.dp.toPx()
                        val r2 = outerR
                        drawLine(
                            color = if (deg == 0) CrimsonRose else Color.White.copy(alpha = if (isMajor) 0.7f else 0.25f),
                            start = Offset(center.x + (r1 * cos(rad)).toFloat(), center.y + (r1 * sin(rad)).toFloat()),
                            end = Offset(center.x + (r2 * cos(rad)).toFloat(), center.y + (r2 * sin(rad)).toFloat()),
                            strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx()
                        )
                    }
                    // Inner rings
                    drawCircle(
                        color = extra.cardBorder,
                        radius = outerR * 0.62f,
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
            }

            // Cardinal letters rotating on the dial
            val cardinalRadiusDp = 108.dp
            listOf(
                "N" to 0.0,
                "E" to 90.0,
                "S" to 180.0,
                "W" to 270.0
            ).forEach { (letter, deg) ->
                val rad = Math.toRadians(deg + animatedDialRotation - 90.0)
                val density = androidx.compose.ui.platform.LocalDensity.current
                val rPx = with(density) { cardinalRadiusDp.toPx() }
                Text(
                    text = letter,
                    color = if (letter == "N") CrimsonRose else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    modifier = Modifier.offset {
                        IntOffset((rPx * cos(rad)).roundToInt(), (rPx * sin(rad)).roundToInt())
                    }
                )
            }

            // Kaaba Medallion orbiting at Qibla bearing relative to dial
            run {
                val kaabaRad = Math.toRadians(qiblaBearing + animatedDialRotation - 90.0)
                val density = androidx.compose.ui.platform.LocalDensity.current
                val rPx = with(density) { 102.dp.toPx() }
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset((rPx * cos(kaabaRad)).roundToInt(), (rPx * sin(kaabaRad)).roundToInt())
                        }
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (isAligned) NoorayaEmerald else NoorayaGold, CircleShape)
                        .background(Color(0xFF17191E))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kaaba_emblem),
                        contentDescription = "Kaaba direction",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            // Center Degree Readout
            Surface(
                modifier = Modifier.size(106.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, if (isAligned) NoorayaEmerald else extra.gold.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "${effectiveAzimuth.roundToInt()}°",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = PrayerCalculator.cardinalDirection(effectiveAzimuth.toDouble()),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isAligned) NoorayaEmerald else extra.gold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Stat cards: Qibla & Distance
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(extra.goldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Explore, null, tint = extra.gold, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Qibla", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${qiblaBearing.roundToInt()}° ${PrayerCalculator.cardinalDirection(qiblaBearing)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, extra.cardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(extra.goldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Straighten, null, tint = extra.gold, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Distance", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "%,d km".format(distanceKm),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Hint card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, extra.cardBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (sensorAvailable) {
                            "Hold your phone flat and turn until the Kaaba reaches the top."
                        } else {
                            "Compass sensor unavailable on this device. Use the dial slider below to preview orientation."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!sensorAvailable) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Slider(
                        value = manualOffsetDeg,
                        onValueChange = {
                            manualOffsetDeg = it
                            if (kotlin.math.abs(((qiblaBearing - it + 540.0) % 360.0) - 180.0) <= 3.0) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        valueRange = 0f..359f,
                        colors = SliderDefaults.colors(
                            thumbColor = extra.gold,
                            activeTrackColor = extra.gold
                        )
                    )
                }
            }
        }
    }

    if (showCitySheet) {
        CitySelectorBottomSheet(
            selectedCity = userState.selectedCity,
            onSelectCity = {
                onSelectCity(it)
                showCitySheet = false
            },
            onDetectGpsLocation = onDetectGpsLocation,
            onDismiss = { showCitySheet = false }
        )
    }
}
