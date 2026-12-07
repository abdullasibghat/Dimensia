package com.memorelle.app.engine

import android.content.Context
import android.os.BatteryManager
import com.memorelle.app.domain.model.SafeZoneConfig
import com.memorelle.app.domain.model.SafeZoneEvent
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class SafeZoneMonitor {

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusMeters = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusMeters * c
    }

    fun evaluatePosition(
        config: SafeZoneConfig,
        currentLat: Double,
        currentLng: Double,
        batteryPct: Int,
        note: String = "Location check"
    ): SafeZoneEvent {
        val startNs = System.nanoTime()
        val dist = distanceMeters(config.centerLat, config.centerLng, currentLat, currentLng)
        val isOutside = config.isActive && dist > config.radiusMeters
        val delayMs = ((System.nanoTime() - startNs) / 1_000_000L).coerceAtLeast(1L)

        return SafeZoneEvent(
            timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            distanceMeters = dist,
            radiusMeters = config.radiusMeters,
            isOutside = isOutside,
            alertDelayMs = delayMs,
            batteryLevelPct = batteryPct,
            note = if (isOutside) "ALERT: Outside safe zone ($note)" else "Inside safe zone ($note)"
        )
    }

    fun readBatteryPercentage(context: Context): Int {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        return bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 100
    }
}
