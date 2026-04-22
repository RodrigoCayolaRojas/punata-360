package com.punata360.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MergeType
import androidx.compose.material3.*
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.android.gms.location.LocationServices
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import androidx.compose.ui.viewinterop.AndroidView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CensoScreen(navController:  NavController) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf("Transporte") }
    var tipoSeleccionado by remember { mutableStateOf("Micro") }
    
    var categoryExpanded by remember { mutableStateOf(false) }
    val categories = listOf("Transporte", "Turismo", "Gastronomía", "Hoteles")

    var typeExpanded by remember { mutableStateOf(false) }
    val typesMap = mapOf(
        "Transporte" to listOf("Micro", "Trufi", "Taxi"),
        "Turismo" to listOf("Plaza", "Museo", "Parque"),
        "Gastronomía" to listOf("Restaurante", "Pensión", "Cafetería"),
        "Hoteles" to listOf("Hotel", "Residencial", "Alojamiento")
    )
    val currentTypes = typesMap[categoriaSeleccionada] ?: emptyList()

    LaunchedEffect(categoriaSeleccionada) {
        if (!currentTypes.contains(tipoSeleccionado) && currentTypes.isNotEmpty()) {
            tipoSeleccionado = currentTypes[0]
        }
    }
    
    var latitud by remember { mutableStateOf<Double?>(null) }
    var longitud by remember { mutableStateOf<Double?>(null) }
    var obteniendoUbicacion by remember { mutableStateOf(false) }
    var showMapDialog by remember { mutableStateOf(false) }
    
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission Granted, fetch location
            obteniendoUbicacion = true
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    latitud = location.latitude
                    longitud = location.longitude
                }
                obteniendoUbicacion = false
            }.addOnFailureListener {
                obteniendoUbicacion = false
            }
        } else {
            obteniendoUbicacion = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro Punata 360") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Datos del Lugar / Servicio", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(15.dp))
            
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = it }
            ) {
                OutlinedTextField(
                    value = categoriaSeleccionada,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría Principal") },
                    leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                categoriaSeleccionada = selectionOption
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(15.dp))

            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }
            ) {
                OutlinedTextField(
                    value = tipoSeleccionado,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo Específico") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.MergeType, contentDescription = null) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    currentTypes.forEach { selectionOption ->
                        DropdownMenuItem(
                            text = { Text(selectionOption) },
                            onClick = {
                                tipoSeleccionado = selectionOption
                                typeExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(15.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre (Ej: Pensión Doña Mary)") },
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(30.dp))
            Text("Ubicación Exacta GPS", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray)
                    .padding(15.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (latitud == null) "Coordenadas no seleccionadas" else "Lat: ${String.format("%.4f", latitud)}\nLng: ${String.format("%.4f", longitud)}")
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.Center) {
                        Button(onClick = { showMapDialog = true }) {
                            Text("Abrir Mapa")
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = {
                                when (PackageManager.PERMISSION_GRANTED) {
                                    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) -> {
                                        obteniendoUbicacion = true
                                        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                            if (location != null) {
                                                latitud = location.latitude
                                                longitud = location.longitude
                                            }
                                            obteniendoUbicacion = false
                                        }
                                    }
                                    else -> requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                        ) {
                            Icon(Icons.Default.GpsFixed, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Auto GPS", fontSize = 12.sp)
                        }
                    }
                }
            }

            if (showMapDialog) {
                Dialog(
                    onDismissRequest = { showMapDialog = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            factory = { ctx ->
                                MapView(ctx).apply {
                                    setMultiTouchControls(true)
                                    controller.setZoom(17.0)
                                    controller.setCenter(if (latitud != null) GeoPoint(latitud!!, longitud!!) else GeoPoint(-17.5446, -65.8340))
        
                                    val marker = Marker(this)
                                    marker.id = "user_marker"
                                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    if (latitud != null) {
                                        marker.position = GeoPoint(latitud!!, longitud!!)
                                        overlays.add(marker)
                                    }
        
                                    val mReceive = object : MapEventsReceiver {
                                        override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                                            latitud = p.latitude
                                            longitud = p.longitude
                                            return true
                                        }
                                        override fun longPressHelper(p: GeoPoint) = false
                                    }
                                    overlays.add(MapEventsOverlay(mReceive))
                                }
                            },
                            update = { view ->
                                if (latitud != null && longitud != null) {
                                    val p = GeoPoint(latitud!!, longitud!!)
                                    view.controller.animateTo(p)
                                    var marker = view.overlays.find { it is Marker && it.id == "user_marker" } as Marker?
                                    if (marker == null) {
                                        marker = Marker(view).apply {
                                            id = "user_marker"
                                            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                        }
                                        view.overlays.add(marker)
                                    }
                                    marker.position = p
                                    view.invalidate()
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Botón flotante para confirmar y cerrar el mapa
                        Button(
                            onClick = { showMapDialog = false },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(20.dp)
                                .fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Blue)
                        ) {
                            Text("CONFIRMAR UBICACIÓN", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    // Here we'd save to Firestore
                    // Requires Firebase initialization and valid google-services.json
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
            ) {
                Text("GUARDAR REGISTRO", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
