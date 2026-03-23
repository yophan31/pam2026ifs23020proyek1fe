package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.events

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.KategoriEnum
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.ResponseSportEventData
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*

@Composable
fun EventsAddScreen(navController: NavHostController, snackbarHost: SnackbarHostState,
                    authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    var isLoading    by remember { mutableStateOf(false) }
    val authToken    = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (uiStateAuth.auth !is AuthUIState.Success) { RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        uiStateEvent.eventAdd = EventActionUIState.Loading
    }

    LaunchedEffect(uiStateEvent.eventAdd) {
        when (val s = uiStateEvent.eventAdd) {
            is EventActionUIState.Success -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, s.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Events.path, true); isLoading = false }
            is EventActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isLoading = false }
            else -> Unit
        }
    }

    if (isLoading) { LoadingUI(); return }

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Tambah Event Olahraga", showBackButton = true, showMenu = false)
        Box(Modifier.weight(1f)) {
            EventFormUI(existingEvent = null) { title, desc, kategori, tanggal, lokasi, status, penyelenggara ->
                if (authToken.value == null) return@EventFormUI
                isLoading = true
                sportEventViewModel.postEvent(authToken.value!!, title, desc, kategori, tanggal, lokasi, status, penyelenggara)
            }
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun EventsEditScreen(navController: NavHostController, snackbarHost: SnackbarHostState,
                     authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel, eventId: String) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    var isLoading    by remember { mutableStateOf(false) }
    var event        by remember { mutableStateOf<ResponseSportEventData?>(null) }
    val authToken    = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        if (uiStateAuth.auth !is AuthUIState.Success) { RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        uiStateEvent.event = SportEventUIState.Loading
        uiStateEvent.eventChange = EventActionUIState.Loading
        sportEventViewModel.getEventById(authToken.value!!, eventId)
    }

    LaunchedEffect(uiStateEvent.event) {
        if (uiStateEvent.event !is SportEventUIState.Loading) {
            if (uiStateEvent.event is SportEventUIState.Success) { event = (uiStateEvent.event as SportEventUIState.Success).data; isLoading = false }
            else { RouteHelper.back(navController); isLoading = false }
        }
    }

    LaunchedEffect(uiStateEvent.eventChange) {
        when (val s = uiStateEvent.eventChange) {
            is EventActionUIState.Success -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, s.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.EventsDetail.path.replace("{eventId}", eventId),
                    popUpTo = ConstHelper.RouteNames.EventsDetail.path.replace("{eventId}", eventId), removeBackStack = true)
                isLoading = false }
            is EventActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isLoading = false }
            else -> Unit
        }
    }

    if (isLoading || event == null) { LoadingUI(); return }

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Ubah Event Olahraga", showBackButton = true, showMenu = false)
        Box(Modifier.weight(1f)) {
            EventFormUI(existingEvent = event) { title, desc, kategori, tanggal, lokasi, status, penyelenggara ->
                isLoading = true
                sportEventViewModel.putEvent(authToken.value!!, eventId, title, desc, kategori, tanggal, lokasi, status, penyelenggara)
            }
        }
        BottomNavComponent(navController)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormUI(existingEvent: ResponseSportEventData?, onSave: (String, String, String, String, String, String, String) -> Unit) {
    var title         by remember { mutableStateOf(existingEvent?.title         ?: "") }
    var description   by remember { mutableStateOf(existingEvent?.description   ?: "") }
    var kategori      by remember { mutableStateOf(existingEvent?.kategori      ?: "") }
    var tanggalEvent  by remember { mutableStateOf(existingEvent?.tanggalEvent  ?: "") }
    var lokasi        by remember { mutableStateOf(existingEvent?.lokasi        ?: "") }
    var status        by remember { mutableStateOf(existingEvent?.status        ?: "akan datang") }
    var penyelenggara by remember { mutableStateOf(existingEvent?.penyelenggara ?: "") }
    var expandedKat   by remember { mutableStateOf(false) }
    var showError     by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (showError) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                Text("Semua field wajib diisi!", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Medium)
            }
        }

        Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardElevation(2.dp),
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Informasi Event", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Nama Event *") },
                    leadingIcon = { Icon(Icons.Default.SportsSoccer, null) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)

                ExposedDropdownMenuBox(expanded = expandedKat, onExpandedChange = { expandedKat = it }, modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(value = kategori, onValueChange = {}, readOnly = true, label = { Text("Kategori Olahraga *") },
                        leadingIcon = { Icon(Icons.Default.Category, null) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedKat) },
                        shape = RoundedCornerShape(12.dp), colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(), modifier = Modifier.menuAnchor().fillMaxWidth())
                    ExposedDropdownMenu(expanded = expandedKat, onDismissRequest = { expandedKat = false }) {
                        KategoriEnum.getAllFullNames().forEach { name ->
                            DropdownMenuItem(text = { Text(name) }, onClick = { kategori = name; expandedKat = false })
                        }
                    }
                }

                OutlinedTextField(value = tanggalEvent, onValueChange = { tanggalEvent = it }, label = { Text("Tanggal Event * (cth: 2026-08-17)") },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, null) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)

                OutlinedTextField(value = lokasi, onValueChange = { lokasi = it }, label = { Text("Lokasi / Stadion *") },
                    leadingIcon = { Icon(Icons.Default.LocationOn, null) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)

                OutlinedTextField(value = penyelenggara, onValueChange = { penyelenggara = it }, label = { Text("Penyelenggara *") },
                    leadingIcon = { Icon(Icons.Default.Groups, null) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(), singleLine = true)

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Deskripsi *") },
                    leadingIcon = { Icon(Icons.Default.Info, null) }, shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(120.dp), maxLines = 5, minLines = 3)
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardElevation(2.dp),
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text("Status Event *", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                listOf("akan datang", "berlangsung", "selesai").forEach { opt ->
                    val selected = status == opt
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { status = opt }.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        RadioButton(selected = selected, onClick = null)
                        Text(opt.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(onClick = {
            if (title.isBlank() || description.isBlank() || kategori.isBlank() || tanggalEvent.isBlank() || lokasi.isBlank() || penyelenggara.isBlank()) {
                showError = true; return@Button
            }
            showError = false
            onSave(title, description, kategori, tanggalEvent, lokasi, status, penyelenggara)
        }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(Icons.Default.Save, null); Spacer(Modifier.width(8.dp))
            Text(if (existingEvent == null) "Simpan Event" else "Simpan Perubahan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(100.dp))
    }
}
