package com.zikri.islamicapp.ui.screens

import android.Manifest
import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.ui.theme.GoldSoft
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.City
import com.zikri.islamicapp.util.LocationHelper
import com.zikri.islamicapp.util.NotificationHelper
import com.zikri.islamicapp.util.PrayerCalc
import com.zikri.islamicapp.util.PrayerTimes
import com.zikri.islamicapp.util.prayerNameAr
import com.zikri.islamicapp.util.prayerNameEn
import com.zikri.islamicapp.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun PrayerScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit, onOpenQibla: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val s = state.settings
    var showCities by remember { mutableStateOf(false) }
    var showMethods by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            LocationHelper.requestSingle(ctx) { loc ->
                if (loc != null) {
                    vm.setLocation(loc.latitude, loc.longitude, "")
                    AppUtil.toast(ctx, bi(lang, "تم تحديد موقعك", "Location detected"))
                } else {
                    AppUtil.toast(ctx, bi(lang, "تعذر تحديد الموقع، اختر مدينتك يدويًا", "Could not detect location, pick your city manually"))
                }
            }
        } else {
            AppUtil.toast(ctx, bi(lang, "لم يُمنح إذن الموقع، يمكنك اختيار مدينتك يدويًا", "Location permission denied; you can pick your city manually"))
        }
    }

    fun detectLocation() {
        if (LocationHelper.hasPermission(ctx)) {
            LocationHelper.requestSingle(ctx) { loc ->
                if (loc != null) {
                    vm.setLocation(loc.latitude, loc.longitude, "")
                    AppUtil.toast(ctx, bi(lang, "تم تحديد موقعك", "Location detected"))
                } else {
                    AppUtil.toast(ctx, bi(lang, "تعذر تحديد الموقع، اختر مدينتك يدويًا", "Could not detect location, pick your city manually"))
                }
            }
        } else {
            locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    val lat = s.lat
    val lon = s.lon
    val method = PrayerCalc.method(s.calcMethod)
    val times: PrayerTimes? = if (lat != null && lon != null) {
        val cal = Calendar.getInstance()
        PrayerCalc.compute(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
            lat, lon, PrayerCalc.localTimezoneHours(), method, s.asrHanafi
        )
    } else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "مواقيت الصلاة", "Prayer Times"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            // Location card
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.LocationOn, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "الموقع", "Location"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = when {
                                lat != null && lon != null -> s.city.ifBlank { "%.3f, %.3f".format(lat, lon) }
                                else -> bi(lang, "لم يُحدَّد الموقع", "Location not set")
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    TonalButton(
                        text = bi(lang, "تحديد موقعي", "Detect my location"),
                        icon = Icons.Rounded.LocationOn,
                        onClick = { detectLocation() },
                        modifier = Modifier.weight(1f)
                    )
                    TonalButton(
                        text = bi(lang, "اختيار مدينة", "Pick a city"),
                        onClick = { showCities = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (times == null) {
                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Text(
                        bi(
                            lang,
                            "حدّد موقعك بإذن الموقع أو اختر مدينتك من القائمة لعرض مواقيت الصلاة واتجاه القبلة. بعد ذلك تعمل الميزتان دون إنترنت.",
                            "Set your location (with permission) or pick your city to see prayer times and the Qibla direction. Both then work offline."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                // Next prayer countdown
                val cal = Calendar.getInstance()
                cal.timeInMillis = nowMillis
                val nowHours = cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0 + cal.get(Calendar.SECOND) / 3600.0
                val (nextKey, remaining) = PrayerCalc.nextPrayer(times, nowHours)
                val totalSec = (remaining * 3600).roundToInt().coerceAtLeast(0)
                val hh = totalSec / 3600
                val mm = (totalSec % 3600) / 60
                val ss = totalSec % 60
                val countdown = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)
                val nextTime = when (nextKey) {
                    "fajr" -> times.fajr
                    "dhuhr" -> times.dhuhr
                    "asr" -> times.asr
                    "maghrib" -> times.maghrib
                    else -> times.isha
                }

                Spacer(Modifier.height(12.dp))
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Text(
                        bi(lang, "الصلاة القادمة", "Next prayer"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = bi(lang, "صلاة ${prayerNameAr(nextKey)}", "${prayerNameEn(nextKey)} prayer"),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = AppUtil.formatTime(nextTime, lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = countdown,
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        bi(lang, "متبقٍ للصلاة القادمة", "remaining until next prayer"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    times.asList().forEach { (key, hours) ->
                        val isNext = key == nextKey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(
                                        if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(50)
                                    )
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = bi(lang, prayerNameAr(key), prayerNameEn(key)),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                if (key == "sunrise") {
                                    Text(
                                        bi(lang, "شروق الشمس — ليس وقت صلاة", "Sunrise — not a prayer time"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = AppUtil.formatTime(hours, lang),
                                style = MaterialTheme.typography.titleLarge,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionHeader(bi(lang, "طريقة الحساب", "Calculation method"))
            ZikriCard(onClick = { showMethods = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.AccessTime, MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pick(lang, method.ar, method.en), style = MaterialTheme.typography.titleMedium)
                        Text(
                            bi(
                                lang,
                                "الفجر ${method.fajr}° • العشاء ${if (method.ishaMinutes > 0) "بعد المغرب ${method.ishaMinutes} دقيقة" else "${method.isha}°"}",
                                "Fajr ${method.fajr}° • Isha ${if (method.ishaMinutes > 0) "${method.ishaMinutes} min after Maghrib" else "${method.isha}°"}"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(bi(lang, "تغيير", "Change"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(10.dp))
                Text(bi(lang, "مذهب العصر", "Asr madhhab"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "الجمهور (شافعي)", "Majority (Shafi'i)"), !s.asrHanafi, { vm.setAsrHanafi(false) })
                    Pill(bi(lang, "الحنفي", "Hanafi"), s.asrHanafi, { vm.setAsrHanafi(true) })
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionHeader(bi(lang, "تنبيهات الصلاة", "Prayer alerts"))
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.NotificationsActive, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "تنبيه عند دخول الوقت", "Alert at prayer time"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            bi(lang, "تُجدول التنبيهات على الجهاز لسبعة أيام قادمة", "Alerts are scheduled on-device for the next seven days"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = s.notifPrayer,
                        onCheckedChange = { on ->
                            if (on && android.os.Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(ctx)) {
                                AppUtil.toast(ctx, bi(lang, "فعّل صلاحية الإشعارات من إعدادات النظام", "Enable notification permission in system settings"))
                            }
                            if (on && lat == null) {
                                AppUtil.toast(ctx, bi(lang, "حدّد موقعك أولًا", "Set your location first"))
                            }
                            vm.setNotif("prayer", on)
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    bi(lang, "نغمة التنبيه: ", "Alert sound: ") + if (s.adhanSound == "silent") bi(lang, "صامت", "Silent") else bi(lang, "نغمة النظام", "System sound"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                TonalButton(
                    text = bi(lang, "بوصلة القبلة", "Qibla compass"),
                    icon = Icons.Rounded.Explore,
                    onClick = onOpenQibla
                )
            }

            Spacer(Modifier.height(10.dp))
            Text(
                bi(
                    lang,
                    "تُحسب المواقيت فلكيًا على جهازك حسب إحداثيات موقعك وطريقة الحساب المختارة. قد تختلف دقائق قليلة عن التقويم المحلي؛ يُرجى مراجعة الجهة الشرعية في بلدك.",
                    "Times are computed astronomically on your device from your coordinates and chosen method. They may differ by a few minutes from your local calendar; please defer to your local religious authority."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showCities) {
        CityPickerDialog(lang, onDismiss = { showCities = false }) { c ->
            vm.setLocation(c.lat, c.lon, pick(lang, c.ar, c.en))
            showCities = false
            AppUtil.toast(ctx, bi(lang, "تم تحديد المدينة: ${c.ar}", "City set: ${c.en}"))
        }
    }

    if (showMethods) {
        AlertDialog(
            onDismissRequest = { showMethods = false },
            title = { Text(bi(lang, "طريقة الحساب", "Calculation method")) },
            text = {
                LazyColumn(modifier = Modifier.height(380.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(PrayerCalc.methods, key = { it.id }) { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (m.id == s.calcMethod) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        Modifier
                                    )
                            ) {
                                Text(pick(lang, m.ar, m.en), style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Fajr ${m.fajr}° • Isha ${if (m.ishaMinutes > 0) "${m.ishaMinutes} min" else "${m.isha}°"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = {
                                vm.setCalcMethod(m.id)
                                showMethods = false
                            }) { Text(bi(lang, "اختيار", "Select")) }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showMethods = false }) { Text(bi(lang, "إغلاق", "Close")) } }
        )
    }
}

@Composable
fun CityPickerDialog(lang: String, onDismiss: () -> Unit, onPick: (City) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) PrayerCalc.cities
        else PrayerCalc.cities.filter { AppUtil.matches("${it.ar} ${it.en}", query) }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi(lang, "اختر مدينتك", "Choose your city")) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(bi(lang, "ابحث عن مدينة…", "Search a city…")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.height(340.dp)) {
                    items(filtered, key = { it.en }) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .then(Modifier)
                                .background(Color.Transparent)
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(pick(lang, c.ar, c.en), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            TextButton(onClick = { onPick(c) }) { Text(bi(lang, "اختيار", "Select")) }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(bi(lang, "إلغاء", "Cancel")) } }
    )
}

// ---------------------------------------------------------------------------
// Qibla compass
// ---------------------------------------------------------------------------

@Composable
fun QiblaScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val s = state.settings
    var showCities by remember { mutableStateOf(false) }
    var azimuth by remember { mutableFloatStateOf(0f) }
    var accuracy by remember { mutableStateOf(0) }
    var hasSensor by remember { mutableStateOf(true) }

    val lat = s.lat
    val lon = s.lon
    val qibla = if (lat != null && lon != null) PrayerCalc.qiblaBearing(lat, lon).toFloat() else 0f

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        if (result.values.any { it }) {
            LocationHelper.requestSingle(ctx) { loc ->
                if (loc != null) vm.setLocation(loc.latitude, loc.longitude, "")
            }
        }
    }

    DisposableEffect(lat, lon) {
        val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        if (sm == null) {
            hasSensor = false
            onDispose { }
        } else {
            val rotation = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
            val declination = if (lat != null && lon != null) {
                GeomagneticField(lat.toFloat(), lon.toFloat(), 0f, System.currentTimeMillis()).declination
            } else 0f
            val rotationMatrix = FloatArray(9)
            val orientation = FloatArray(3)
            var gravity: FloatArray? = null
            var geomagnetic: FloatArray? = null

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            azimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + declination) + 360f) % 360f
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            gravity = event.values.clone()
                            val g = gravity
                            val m = geomagnetic
                            if (g != null && m != null) {
                                if (SensorManager.getRotationMatrix(rotationMatrix, null, g, m)) {
                                    SensorManager.getOrientation(rotationMatrix, orientation)
                                    azimuth = ((Math.toDegrees(orientation[0].toDouble()).toFloat() + declination) + 360f) % 360f
                                }
                            }
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            geomagnetic = event.values.clone()
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, acc: Int) {
                    accuracy = acc
                }
            }
            if (rotation != null) {
                sm.registerListener(listener, rotation, SensorManager.SENSOR_DELAY_UI)
            } else if (accel != null && mag != null) {
                sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
                sm.registerListener(listener, mag, SensorManager.SENSOR_DELAY_UI)
            } else {
                hasSensor = false
            }
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val needleRotation by animateFloatAsState(
        targetValue = qibla,
        animationSpec = tween(300),
        label = "qiblaNeedle"
    )
    val dialRotation by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = tween(250),
        label = "qiblaDial"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "بوصلة القبلة", "Qibla Compass"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (lat == null || lon == null) {
                ZikriCard {
                    Text(
                        bi(
                            lang,
                            "لتحديد اتجاه القبلة نحتاج موقعك الجغرافي. بعد تحديد الموقع مرة واحدة تعمل البوصلة دون إنترنت.",
                            "To determine the Qibla direction we need your location. Once set, the compass works offline."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrimaryButton(
                            text = bi(lang, "تحديد موقعي", "Detect my location"),
                            icon = Icons.Rounded.LocationOn,
                            onClick = {
                                if (LocationHelper.hasPermission(ctx)) {
                                    LocationHelper.requestSingle(ctx) { loc ->
                                        if (loc != null) vm.setLocation(loc.latitude, loc.longitude, "")
                                    }
                                } else {
                                    locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TonalButton(
                            text = bi(lang, "اختيار مدينة", "Pick a city"),
                            onClick = { showCities = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            if (!hasSensor) {
                ZikriCard {
                    Text(
                        bi(
                            lang,
                            "جهازك لا يحتوي على مستشعرات اتجاه مناسبة. يمكنك استخدام زاوية القبلة المحسوبة أدناه مع أي بوصلة.",
                            "Your device does not have suitable orientation sensors. You can use the computed Qibla angle below with any compass."
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Spacer(Modifier.height(12.dp))
            }

            // Compass canvas
            val primary = MaterialTheme.colorScheme.primary
            val gold = GoldSoft
            val surface = MaterialTheme.colorScheme.surface
            val onSurface = MaterialTheme.colorScheme.onSurface
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                Canvas(modifier = Modifier.size(300.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension / 2f - 8.dp.toPx()
                    drawCircle(color = surface, radius = radius, center = Offset(cx, cy))
                    drawCircle(color = primary.copy(alpha = 0.25f), radius = radius, center = Offset(cx, cy), style = Stroke(width = 3.dp.toPx()))

                    // Dial rotates opposite to phone heading
                    rotate(dialRotation, Offset(cx, cy)) {
                        for (i in 0 until 72) {
                            val angle = i * 5.0
                            val long = i % 18 == 0
                            val tickLen = if (long) 16.dp.toPx() else 7.dp.toPx()
                            val rad = Math.toRadians(angle - 90.0)
                            val start = Offset(
                                cx + (Math.cos(rad) * (radius - tickLen)).toFloat(),
                                cy + (Math.sin(rad) * (radius - tickLen)).toFloat()
                            )
                            val end = Offset(
                                cx + (Math.cos(rad) * (radius - 2.dp.toPx())).toFloat(),
                                cy + (Math.sin(rad) * (radius - 2.dp.toPx())).toFloat()
                            )
                            drawLine(
                                color = if (long) primary else primary.copy(alpha = 0.45f),
                                start = start, end = end,
                                strokeWidth = if (long) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        val paint = android.graphics.Paint().apply {
                            color = onSurface.toArgb()
                            textSize = 16.sp.toPx()
                            textAlign = android.graphics.Paint.Align.CENTER
                            isAntiAlias = true
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                        val letters = listOf("N" to 0.0, "E" to 90.0, "S" to 180.0, "W" to 270.0)
                        letters.forEach { (letter, angle) ->
                            val rad = Math.toRadians(angle - 90.0)
                            val r = radius - 34.dp.toPx()
                            val x = cx + (Math.cos(rad) * r).toFloat()
                            val y = cy + (Math.sin(rad) * r).toFloat() + 5.dp.toPx()
                            drawContext.canvas.nativeCanvas.drawText(letter, x, y, paint)
                        }
                        // Kaaba marker at qibla bearing on the dial
                        val qRad = Math.toRadians(qibla.toDouble() - 90.0)
                        val qR = radius - 58.dp.toPx()
                        val qx = cx + (Math.cos(qRad) * qR).toFloat()
                        val qy = cy + (Math.sin(qRad) * qR).toFloat()
                        drawCircle(color = gold, radius = 20.dp.toPx(), center = Offset(qx, qy))
                        drawRect(
                            color = Color(0xFF1A1405),
                            topLeft = Offset(qx - 9.dp.toPx(), qy - 9.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 18.dp.toPx())
                        )
                        drawRect(
                            color = gold,
                            topLeft = Offset(qx - 9.dp.toPx(), qy - 3.dp.toPx()),
                            size = androidx.compose.ui.geometry.Size(18.dp.toPx(), 3.dp.toPx())
                        )
                    }

                    // Fixed pointer at top
                    val tipY = cy - radius + 2.dp.toPx()
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(cx, tipY + 26.dp.toPx())
                        lineTo(cx - 11.dp.toPx(), tipY)
                        lineTo(cx + 11.dp.toPx(), tipY)
                        close()
                    }
                    drawPath(path, color = primary)

                    // Center needle pointing to qibla relative to phone heading
                    rotate(needleRotation - azimuth, Offset(cx, cy)) {
                        val needle = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx, cy - radius + 78.dp.toPx())
                            lineTo(cx - 9.dp.toPx(), cy)
                            lineTo(cx + 9.dp.toPx(), cy)
                            close()
                        }
                        drawPath(needle, color = primary.copy(alpha = 0.85f))
                    }
                    drawCircle(color = surface, radius = 10.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(color = primary, radius = 6.dp.toPx(), center = Offset(cx, cy))
                }
            }

            if (lat != null && lon != null) {
                ZikriCard {
                    Text(
                        text = "%.1f°".format(qibla),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        bi(lang, "زاوية القبلة من الشمال الحقيقي", "Qibla angle from true north"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = bi(
                            lang,
                            "وجّه أعلى الهاتف نحو العلامة الذهبية (الكعبة) على البوصلة. اتجاه هاتفك الحالي: ${azimuth.roundToInt()}°",
                            "Point the top of your phone toward the gold Kaaba marker on the compass. Current heading: ${azimuth.roundToInt()}°"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    val accText = when (accuracy) {
                        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> bi(lang, "دقة المستشعر: عالية", "Sensor accuracy: high")
                        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> bi(lang, "دقة المستشعر: متوسطة", "Sensor accuracy: medium")
                        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> bi(lang, "دقة المستشعر: منخفضة", "Sensor accuracy: low")
                        else -> bi(lang, "دقة المستشعر: غير موثوقة — أعد المعايرة", "Sensor accuracy: unreliable — recalibrate")
                    }
                    Text(
                        accText,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (accuracy >= SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "إرشادات المعايرة", "Calibration instructions"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                listOf(
                    bi(lang, "أبعد الهاتف عن المعادن والأجهزة المغناطيسية والمفاتيح.", "Keep the phone away from metal, magnets and key fobs."),
                    bi(lang, "حرّك الهاتف على شكل رقم 8 في الهواء عدة مرات حتى تتحسن الدقة.", "Move the phone in a figure-8 motion several times until accuracy improves."),
                    bi(lang, "أمسك الهاتف أفقيًا وثبّته بعيدًا عن الحائط، ووجّه أعلاه نحو الشمال ثم أدره نحو القبلة.", "Hold the phone flat and steady, away from walls, point the top north then turn toward the Qibla."),
                    bi(lang, "إذا كانت القراءة متذبذبة فأعد المعايرة أو أعد تشغيل التطبيق.", "If readings fluctuate, recalibrate or restart the app."),
                    bi(lang, "البوصلة تعمل دون إنترنت بعد تحديد الموقع، ودقة الاتجاه تقديرية.", "The compass works offline after setting your location; direction accuracy is approximate.")
                ).forEach { line ->
                    Row(modifier = Modifier.padding(vertical = 3.dp)) {
                        Text("•  ", color = MaterialTheme.colorScheme.primary)
                        Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TonalButton(text = bi(lang, "تغيير المدينة", "Change city"), onClick = { showCities = true })
                TonalButton(text = bi(lang, "تحديث الموقع", "Refresh location"), onClick = {
                    if (LocationHelper.hasPermission(ctx)) {
                        LocationHelper.requestSingle(ctx) { loc ->
                            if (loc != null) vm.setLocation(loc.latitude, loc.longitude, "")
                        }
                    } else {
                        locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }
                })
            }
        }
    }

    if (showCities) {
        CityPickerDialog(lang, onDismiss = { showCities = false }) { c ->
            vm.setLocation(c.lat, c.lon, pick(lang, c.ar, c.en))
            showCities = false
        }
    }
}
