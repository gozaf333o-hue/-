package com.example.util

import com.example.model.CityCoordinate
import com.example.model.PrayerTimeEntry
import java.util.Calendar
import java.util.Locale
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private fun degToRad(deg: Double) = deg * Math.PI / 180.0
    private fun radToDeg(rad: Double) = rad * 180.0 / Math.PI

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(a: Double): Double {
        var res = a - 24.0 * floor(a / 24.0)
        if (res < 0) res += 24.0
        return res
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d

        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqT = q / 15.0 - fixHour(ra)
        return decl to eqT
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, ccw: Boolean): Double {
        val (decl, eqT) = sunPosition(jd)
        val noon = fixHour(12.0 - eqT)
        val denom = (cos(degToRad(decl)) * cos(degToRad(lat))).let {
            if (kotlin.math.abs(it) < 1e-6) 1e-6 else it
        }
        val cosVal = ((-sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(lat))) / denom)
            .coerceIn(-1.0, 1.0)
        val t = radToDeg(acos(cosVal)) / 15.0
        return noon + if (ccw) -t else t
    }

    private fun asrTime(jd: Double, lat: Double): Double {
        val (decl, eqT) = sunPosition(jd)
        val noon = fixHour(12.0 - eqT)
        val angle = -radToDeg(atan(1.0 / (1.0 + tan(degToRad(kotlin.math.abs(lat - decl))))))
        val denom = (cos(degToRad(decl)) * cos(degToRad(lat))).let {
            if (kotlin.math.abs(it) < 1e-6) 1e-6 else it
        }
        val cosVal = ((-sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(lat))) / denom)
            .coerceIn(-1.0, 1.0)
        val t = radToDeg(acos(cosVal)) / 15.0
        return noon + t
    }

    fun calculatePrayersForToday(
        city: CityCoordinate,
        enabledPrayers: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrayerTimeEntry> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (_, eqT) = sunPosition(jd + 0.5)
        val dhuhrUtc = fixHour(12.0 - eqT)

        val fajrLocal = adjustHour(sunAngleTime(jd + 5.0 / 24.0, city.latitude, 18.5, true), city)
        val dhuhrLocal = adjustHour(dhuhrUtc, city) + 2.0 / 60.0
        val asrLocal = adjustHour(asrTime(jd + 15.0 / 24.0, city.latitude), city)
        val maghribLocal = adjustHour(sunAngleTime(jd + 18.0 / 24.0, city.latitude, 0.833, false), city)
        val ishaLocal = maghribLocal + 1.5 // Umm al-Qura (+90 minutes)

        val rawList = listOf(
            Triple("fajr", "الفجر", fajrLocal),
            Triple("dhuhr", "الظهر", dhuhrLocal),
            Triple("asr", "العصر", asrLocal),
            Triple("maghrib", "المغرب", maghribLocal),
            Triple("isha", "العشاء", ishaLocal)
        )

        var nextFound = false
        val entries = rawList.map { (id, name, decimalHour) ->
            val hour = floor(decimalHour).toInt().coerceIn(0, 23)
            val minute = ((decimalHour - floor(decimalHour)) * 60.0).toInt().coerceIn(0, 59)
            val prayerCal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val epoch = prayerCal.timeInMillis
            val isNext = !nextFound && epoch > nowMillis
            if (isNext) nextFound = true
            PrayerTimeEntry(
                id = id,
                arabicName = name,
                timeFormatted = formatArabic12h(hour, minute),
                epochMillis = epoch,
                isNext = isNext,
                alarmEnabled = id in enabledPrayers
            )
        }.toMutableList()

        // If all prayers today have passed, Fajr tomorrow is next
        if (!nextFound && entries.isNotEmpty()) {
            val first = entries[0]
            entries[0] = first.copy(
                epochMillis = first.epochMillis + 24L * 3600L * 1000L,
                isNext = true
            )
        }
        return entries
    }

    private fun adjustHour(utcHour: Double, city: CityCoordinate): Double {
        return fixHour(utcHour + city.timeZoneOffsetHours - city.longitude / 15.0)
    }

    private fun formatArabic12h(hour24: Int, minute: Int): String {
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, period)
    }

    fun formatCountdown(targetMillis: Long, nowMillis: Long): String {
        val diffSec = ((targetMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val h = diffSec / 3600L
        val m = (diffSec % 3600L) / 60L
        val s = diffSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    fun calculateQiblaBearingDegrees(latitude: Double, longitude: Double): Double {
        val makkahLatRad = degToRad(21.422487)
        val makkahLonRad = degToRad(39.826206)
        val userLatRad = degToRad(latitude)
        val userLonRad = degToRad(longitude)
        val deltaLon = makkahLonRad - userLonRad
        val y = sin(deltaLon) * cos(makkahLatRad)
        val x = cos(userLatRad) * sin(makkahLatRad) - sin(userLatRad) * cos(makkahLatRad) * cos(deltaLon)
        return fixAngle(radToDeg(atan2(y, x)))
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Int {
        val r = 6371.0
        val dLat = degToRad(21.422487 - latitude)
        val dLon = degToRad(39.826206 - longitude)
        val a = (sin(dLat / 2) * sin(dLat / 2) +
            cos(degToRad(latitude)) * cos(degToRad(21.422487)) *
            sin(dLon / 2) * sin(dLon / 2)).coerceIn(0.0, 1.0)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt((1 - a).coerceAtLeast(0.0)))
        return (r * c).toInt()
    }

    fun qiblaArrowAngleDegrees(qiblaBearingDeg: Double, deviceHeadingDeg: Double): Double {
        return fixAngle(qiblaBearingDeg - deviceHeadingDeg)
    }

    fun isFacingQibla(
        qiblaBearingDeg: Double,
        deviceHeadingDeg: Double,
        toleranceDeg: Double = 8.0
    ): Boolean {
        val diff = fixAngle(qiblaBearingDeg - deviceHeadingDeg)
        val shortest = if (diff > 180.0) 360.0 - diff else diff
        return shortest <= toleranceDeg
    }
}
