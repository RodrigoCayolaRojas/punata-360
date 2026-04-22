package com.punata360.screens

import android.content.Context
import android.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polygon
import androidx.compose.foundation.interaction.MutableInteractionSource

@Composable
fun MapScreen(navController: NavController) {
    var activeCategory by remember { mutableStateOf("Transporte") }

    Box(modifier = Modifier.fillMaxSize()) {
        // Map
        OsmMapView(activeCategory = activeCategory)

        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 50.dp, start = 20.dp, end = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .shadow(16.dp, RoundedCornerShape(30.dp), spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f), ambientColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.1f))
                    .background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(30.dp))
                    .padding(horizontal = 15.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = androidx.compose.ui.graphics.Color.Gray)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Buscar destinos...", color = androidx.compose.ui.graphics.Color.Gray, fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.Mic, contentDescription = "Mic", tint = androidx.compose.ui.graphics.Color.Blue)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .shadow(16.dp, CircleShape, spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f), ambientColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.1f))
                    .background(androidx.compose.ui.graphics.Color.White, CircleShape)
                    .clickable { navController.navigate("login") }
                    .padding(12.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = "Login", tint = androidx.compose.ui.graphics.Color.Gray)
            }
        }

        // Bottom Menu
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp, start = 20.dp, end = 20.dp)
                .shadow(24.dp, RoundedCornerShape(25.dp), spotColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.3f), ambientColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.1f))
                .background(androidx.compose.ui.graphics.Color.White, RoundedCornerShape(25.dp))
                .padding(vertical = 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MenuButton(Icons.Default.DirectionsCar, "Transporte", activeCategory) { activeCategory = it }
                MenuButton(Icons.Default.Park, "Turismo", activeCategory) { activeCategory = it }
                MenuButton(Icons.Default.Restaurant, "Comida", activeCategory) { activeCategory = it }
                MenuButton(Icons.Default.Hotel, "Hoteles", activeCategory) { activeCategory = it }
            }
        }
    }
}

@Composable
fun OsmMapView(activeCategory: String) {
    val context = LocalContext.current
    AndroidView(
        factory = {
            MapView(it).apply {
                setBuiltInZoomControls(false)
                setMultiTouchControls(true)
                val mapController = controller
                mapController.setZoom(19.5) // Maximum close-up on the Plaza
                mapController.setCenter(GeoPoint(-17.54524, -65.83631)) // Center exactly on Plaza 18 de Mayo (Fuente)

                // Restrict zoom and scroll limits to Punata municipality area
                minZoomLevel = 14.0
                maxZoomLevel = 21.0
                val punataBounds = org.osmdroid.util.BoundingBox(-17.40, -65.60, -17.70, -65.95)
                setScrollableAreaLimitDouble(punataBounds)
            }
        },
        update = { view ->
            // In a real scenario, fetch Firestore data based on activeCategory here
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun MenuButton(icon: ImageVector, text: String, activeCategory: String, onClick: (String) -> Unit) {
    val isActive = activeCategory == text
    val color = if (isActive) androidx.compose.ui.graphics.Color(0xFFE53935) else androidx.compose.ui.graphics.Color.DarkGray
    val bgColor = if (isActive) androidx.compose.ui.graphics.Color.White else androidx.compose.ui.graphics.Color(0xFFF5F5F5)
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null
        ) { onClick(text) }
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (isActive) Modifier.background(bgColor, CircleShape).border(1.5.dp, androidx.compose.ui.graphics.Color(0xFFE53935), CircleShape)
                    else Modifier.background(bgColor, CircleShape)
                )
                .padding(14.dp)
        ) {
            Icon(icon, contentDescription = text, tint = color)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(text, color = color, fontSize = 12.sp)
    }
}
