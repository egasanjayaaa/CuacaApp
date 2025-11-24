package com.ega.cuacaapp

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.os.LocaleListCompat
import com.google.android.gms.location.LocationServices
import java.util.Locale

// --- PALET WARNA FUTURISTIK ---
val PurpleFuturistic = Color(0xFF6A1B9A)
val PinkFuturistic = Color(0xFFC2185B)
val BlueFuturistic = Color(0xFF1565C0)
val DarkBg = Color(0xFF121212)
val LightBg = Color(0xFFF5F5F5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // State untuk mengatur Mode Gelap/Terang
            var isDarkMode by remember { mutableStateOf(false) }

            CuacaAppTheme(darkTheme = isDarkMode) {
                Scaffold(
                    floatingActionButton = {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // TOMBOL GANTI BAHASA
                            FloatingActionButton(
                                onClick = {
                                    val currentLocale = AppCompatDelegate.getApplicationLocales().get(0)
                                    val newLocale = if (currentLocale?.language == "en") {
                                        LocaleListCompat.forLanguageTags("id")
                                    } else {
                                        LocaleListCompat.forLanguageTags("en")
                                    }
                                    AppCompatDelegate.setApplicationLocales(newLocale)
                                },
                                containerColor = if (isDarkMode) PurpleFuturistic else Color.White
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Ganti Bahasa",
                                    tint = if (isDarkMode) Color.White else BlueFuturistic
                                )
                            }

                            // TOMBOL GANTI TEMA
                            FloatingActionButton(
                                onClick = { isDarkMode = !isDarkMode },
                                containerColor = if (isDarkMode) PinkFuturistic else BlueFuturistic
                            ) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                ) { padding ->
                    MainScreen(modifier = Modifier.padding(padding), isDarkMode = isDarkMode)
                }
            }
        }
    }
}

// --- TAMPILAN UTAMA (SCREEN) ---
@Composable
fun MainScreen(modifier: Modifier = Modifier, isDarkMode: Boolean) {
    val context = LocalContext.current

    // State untuk menyimpan nama lokasi (Default: Mencari...)
    var locationName by remember { mutableStateOf("Mencari lokasi...") }

    // Client untuk akses GPS
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Logika Izin Lokasi
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                // Jika izin diberikan, ambil lokasi terakhir
                try {
                    fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                        if (location != null) {
                            // Convert Koordinat ke Nama Jalan/Kecamatan (Geocoding)
                            try {
                                val geocoder = Geocoder(context, Locale.getDefault())
                                @Suppress("DEPRECATION") // Menggunakan metode lama agar support SDK rendah
                                val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                                if (!addresses.isNullOrEmpty()) {
                                    // Ambil nama Kecamatan (Locality) atau Kecamatan (SubAdminArea)
                                    locationName = addresses[0].locality ?: addresses[0].subAdminArea ?: "Lokasi Tidak Dikenal"
                                }
                            } catch (e: Exception) {
                                locationName = "Gagal memuat alamat"
                            }
                        } else {
                            locationName = "GPS Aktifkan!"
                        }
                    }
                } catch (e: SecurityException) {
                    locationName = "Izin Ditolak"
                }
            } else {
                locationName = "Izin Lokasi Diperlukan"
            }
        }
    )

    // Efek Samping: Jalankan permintaan izin saat aplikasi dibuka
    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            // Jika sudah diizinkan sebelumnya, langsung ambil lokasi
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        @Suppress("DEPRECATION")
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            locationName = addresses[0].locality ?: addresses[0].subAdminArea ?: "Lokasi Tidak Dikenal"
                        }
                    } catch (e: Exception) { locationName = "Error Jaringan" }
                }
            }
        }
    }

    // --- LOGIKA TAMPILAN UI ---
    val bgBrush = Brush.verticalGradient(
        colors = if (isDarkMode) {
            listOf(Color(0xFF0F0C29), Color(0xFF302B63), Color(0xFF24243E))
        } else {
            listOf(Color(0xFFE1BEE7), Color(0xFFF8BBD0), Color(0xFFBBDEFB))
        }
    )

    val cardColor = if(isDarkMode) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.6f)
    val textColor = if(isDarkMode) Color.White else Color.Black

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header Lokasi (DINAMIS SESUAI GPS)
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = textColor)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = locationName, // Menggunakan variabel locationName
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }

        // 2. Info Cuaca Besar
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = null,
                    modifier = Modifier.size(100.dp),
                    tint = if(isDarkMode) Color.Cyan else BlueFuturistic
                )
                Text("27°", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text(stringResource(id = R.string.rain_chance), fontSize = 20.sp, color = textColor)
                Text(
                    "↑31° / ↓23° • ${stringResource(id = R.string.feels_like)} 31°",
                    color = textColor.copy(alpha = 0.7f)
                )
            }
        }

        // 3. Card Peringatan (Payung)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = BlueFuturistic.copy(alpha = 0.8f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Umbrella, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(stringResource(id = R.string.bring_umbrella), color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Hujan terus turun hingga pukul 12.00", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text("6mm", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 4. Perkiraan Per Jam
        item {
            Text(stringResource(id = R.string.forecast_hourly), color = textColor, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(getHourlyData()) { data ->
                    HourlyItem(data, textColor, cardColor)
                }
            }
        }

        // 5. Perkiraan Harian
        item {
            Text(stringResource(id = R.string.forecast_daily), color = textColor, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = cardColor),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    getDailyData().forEach { day ->
                        DailyItem(day, textColor)
                        Divider(color = textColor.copy(alpha = 0.1f))
                    }
                }
            }
        }

        // 6. Grid Detail
        item {
            Column {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridCard(
                        title = stringResource(R.string.uv_index),
                        value = "Sedang",
                        subValue = "3",
                        icon = Icons.Default.WbSunny,
                        modifier = Modifier.weight(1f),
                        color = cardColor, textColor = textColor
                    )
                    GridCard(
                        title = stringResource(R.string.humidity),
                        value = "86%",
                        subValue = "Lebih tinggi dari kemarin",
                        icon = Icons.Default.WaterDrop,
                        modifier = Modifier.weight(1f),
                        color = cardColor, textColor = textColor
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridCard(
                        title = stringResource(R.string.wind),
                        value = "13 km/j",
                        subValue = "Sepoi-sepoi",
                        icon = Icons.Default.Air,
                        modifier = Modifier.weight(1f),
                        color = cardColor, textColor = textColor
                    )
                    GridCard(
                        title = stringResource(R.string.pressure),
                        value = "1010 mb",
                        subValue = "Naik cepat",
                        icon = Icons.Default.Speed,
                        modifier = Modifier.weight(1f),
                        color = cardColor, textColor = textColor
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

// --- ITEM COMPOSABLES ---

@Composable
fun HourlyItem(data: HourlyWeather, textColor: Color, bgColor: Color) {
    Column(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(data.time, color = textColor, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Icon(data.icon, contentDescription = null, tint = textColor)
        Spacer(modifier = Modifier.height(4.dp))
        Text("${data.temp}°", color = textColor, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun DailyItem(data: DailyWeather, textColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(data.day, color = textColor, modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.WaterDrop, contentDescription = null, tint = Color.Cyan, modifier = Modifier.size(16.dp))
            Text("${data.rainChance}%", color = textColor.copy(alpha = 0.7f), fontSize = 12.sp)
        }
        Icon(data.icon, contentDescription = null, tint = textColor)
        Text("${data.maxTemp}°  ${data.minTemp}°", color = textColor)
    }
}

@Composable
fun GridCard(title: String, value: String, subValue: String, icon: ImageVector, modifier: Modifier, color: Color, textColor: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = modifier.height(150.dp),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                Icon(icon, contentDescription = null, tint = textColor.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, color = textColor.copy(alpha = 0.7f), fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(subValue, fontSize = 12.sp, color = textColor.copy(alpha = 0.7f))
        }
    }
}

data class HourlyWeather(val time: String, val temp: Int, val icon: ImageVector)
data class DailyWeather(val day: String, val rainChance: Int, val icon: ImageVector, val maxTemp: Int, val minTemp: Int)

fun getHourlyData() = listOf(
    HourlyWeather("09.00", 27, Icons.Default.Cloud),
    HourlyWeather("10.00", 28, Icons.Default.Cloud),
    HourlyWeather("11.00", 29, Icons.Default.WbSunny),
    HourlyWeather("12.00", 30, Icons.Default.WbSunny),
    HourlyWeather("13.00", 30, Icons.Default.WbSunny)
)

fun getDailyData() = listOf(
    DailyWeather("Hari ini", 100, Icons.Default.Thunderstorm, 31, 23),
    DailyWeather("Sel", 13, Icons.Default.Cloud, 33, 23),
    DailyWeather("Rab", 43, Icons.Default.WaterDrop, 33, 24),
    DailyWeather("Kam", 45, Icons.Default.WaterDrop, 32, 23),
    DailyWeather("Jum", 18, Icons.Default.WbSunny, 33, 23),
    DailyWeather("Sab", 44, Icons.Default.Cloud, 33, 24),
    DailyWeather("Min", 60, Icons.Default.Thunderstorm, 33, 23)
)

@Composable
fun CuacaAppTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    val colors = if (darkTheme) {
        darkColorScheme(
            primary = PurpleFuturistic,
            secondary = PinkFuturistic,
            background = DarkBg
        )
    } else {
        lightColorScheme(
            primary = BlueFuturistic,
            secondary = PinkFuturistic,
            background = LightBg
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}