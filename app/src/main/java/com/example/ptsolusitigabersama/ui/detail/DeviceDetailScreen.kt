package com.example.ptsolusitigabersama.ui.detail

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ptsolusitigabersama.data.model.Device
import com.example.ptsolusitigabersama.data.model.DeviceStatus
import com.example.ptsolusitigabersama.data.model.DeviceType
import com.example.ptsolusitigabersama.viewmodel.DeviceViewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDetailScreen(
    deviceId: Int,
    onBack: () -> Unit,
    viewModel: DeviceViewModel
) {
    val devices by viewModel.devices.collectAsState()
    val device = devices.find { it.id == deviceId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Device Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (device != null) {
                        IconButton(onClick = { viewModel.toggleFavorite(device) }) {
                            Icon(
                                imageVector = if (device.isFavorite) {
                                    Icons.Filled.Star
                                } else {
                                    Icons.Outlined.Star
                                },
                                contentDescription = "Toggle Favorite",
                                tint = if (device.isFavorite) {
                                    Color(0xFFE91E63)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
            )
        }
    ) { padding ->
        if (device == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Device not found",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(onClick = onBack) {
                        Text("Go Back")
                    }
                }
            }
        } else {
            DeviceDetailContent(
                device = device,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DeviceDetailContent(
    device: Device,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Card with Device Icon
        HeaderCard(device = device)

        // Status Card
        StatusCard(device = device)

        // Location Card
        LocationCard(device = device)

        // Technical Info Card
        TechnicalInfoCard(device = device)

    }
}

@Composable
fun HeaderCard(device: Device) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Device Icon
            val icon = when (device.type) {
                DeviceType.camera -> Icons.Default.Videocam
                DeviceType.drone -> Icons.Default.FlightTakeoff
                DeviceType.repeater -> Icons.Default.Router
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }

            // Device Name
            Text(
                text = device.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            // Device Type Chip
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = device.type.name.uppercase(),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun StatusCard(device: Device) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Status Information",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Divider()

            // Connection Status
            InfoRow(
                icon = Icons.Default.Circle,
                label = "Connection",
                value = device.status.name.uppercase(),
                valueColor = if (device.status == DeviceStatus.online) {
                    Color(0xFF4CAF50)
                } else {
                    Color(0xFFF44336)
                }
            )

            // Last Seen
            val lastSeenFormatted = try {
                val zonedDateTime = ZonedDateTime.parse(device.last_seen)
                zonedDateTime.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
            } catch (e: Exception) {
                device.last_seen
            }

            InfoRow(
                icon = Icons.Default.Schedule,
                label = "Last Seen",
                value = lastSeenFormatted
            )

            // Battery (for drones only)
            if (device.type == DeviceType.drone && device.battery != null) {
                val batteryColor = when {
                    device.battery >= 70 -> Color(0xFF4CAF50)
                    device.battery >= 30 -> Color(0xFFFFC107)
                    else -> Color(0xFFF44336)
                }

                InfoRow(
                    icon = Icons.Default.BatteryChargingFull,
                    label = "Battery Level",
                    value = "${device.battery}%",
                    valueColor = batteryColor
                )
            }
        }
    }
}@Composable
fun LocationCard(device: Device) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Location",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Divider()

            InfoRow(
                icon = Icons.Default.LocationOn,
                label = "Site Name",
                value = device.location_name
            )

            InfoRow(
                icon = Icons.Default.MyLocation,
                label = "Coordinates",
                value = "${device.location.lat}, ${device.location.lng}"
            )

            // Google Maps
            val cameraPositionState = rememberCameraPositionState() {
                position = CameraPosition.fromLatLngZoom(
                    LatLng(device.location.lat, device.location.lng),
                    15f // Zoom level (1-21, makin besar makin zoom in)
                )
            }

            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(12.dp)),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = true,
                    myLocationButtonEnabled = false
                )
            ) {
                // Marker untuk lokasi device
                Marker(
                    state = MarkerState(
                        position = LatLng(device.location.lat, device.location.lng)
                    ),
                    title = device.name,
                    snippet = device.location_name
                )
            }
        }
    }
}

@Composable
fun TechnicalInfoCard(device: Device) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.2.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Technical Specifications",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Divider()

            InfoRow(
                icon = Icons.Default.Lan,
                label = "IP Address",
                value = device.ip
            )

            InfoRow(
                icon = Icons.Default.Business,
                label = "Vendor",
                value = device.vendor
            )

            InfoRow(
                icon = Icons.Default.DevicesOther,
                label = "Model",
                value = device.model
            )

            InfoRow(
                icon = Icons.Default.Tag,
                label = "Device ID",
                value = device.id.toString()
            )
        }
    }
}


@Composable
fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = valueColor
        )
    }
}