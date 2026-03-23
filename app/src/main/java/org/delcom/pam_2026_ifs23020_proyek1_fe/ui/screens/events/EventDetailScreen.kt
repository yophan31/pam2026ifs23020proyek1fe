package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.events

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_2026_ifs23020_proyek1_fe.R
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.ResponseSportEventData
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*

@Composable
fun EventDetailScreen(navController: NavHostController, snackbarHost: SnackbarHostState,
                      authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel, eventId: String) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    var isLoading       by remember { mutableStateOf(false) }
    var isConfirmDelete by remember { mutableStateOf(false) }
    var event           by remember { mutableStateOf<ResponseSportEventData?>(null) }
    val authToken       = remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        if (uiStateAuth.auth !is AuthUIState.Success) { RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken.value = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        uiStateEvent.eventDelete = EventActionUIState.Loading
        uiStateEvent.eventChangeCover = EventActionUIState.Loading
        uiStateEvent.event = SportEventUIState.Loading
        sportEventViewModel.getEventById(authToken.value!!, eventId)
    }

    LaunchedEffect(uiStateEvent.event) {
        if (uiStateEvent.event !is SportEventUIState.Loading) {
            isLoading = false
            if (uiStateEvent.event is SportEventUIState.Success) event = (uiStateEvent.event as SportEventUIState.Success).data
            else RouteHelper.back(navController)
        }
    }

    LaunchedEffect(uiStateEvent.eventDelete) {
        when (val s = uiStateEvent.eventDelete) {
            is EventActionUIState.Success -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, s.message)
                RouteHelper.to(navController, ConstHelper.RouteNames.Events.path, true); isLoading = false }
            is EventActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isLoading = false }
            else -> Unit
        }
    }

    LaunchedEffect(uiStateEvent.eventChangeCover) {
        when (val s = uiStateEvent.eventChangeCover) {
            is EventActionUIState.Success -> { event?.updatedAt = System.currentTimeMillis().toString()
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.SUCCESS, s.message); isLoading = false }
            is EventActionUIState.Error -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isLoading = false }
            else -> Unit
        }
    }

    if (isLoading || event == null) { LoadingUI(); return }

    val safeId = event?.id ?: ""
    val detailMenuItems = listOf(
        TopAppBarMenuItem("Ubah Data", Icons.Filled.Edit, null, onClick = {
            RouteHelper.to(navController, ConstHelper.RouteNames.EventsEdit.path.replace("{eventId}", safeId))
        }),
        TopAppBarMenuItem("Hapus Data", Icons.Filled.Delete, null, onClick = { isConfirmDelete = true }, isDestructive = true)
    )

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Detail Event", showBackButton = true, customMenuItems = detailMenuItems, elevation = 0)
        Box(Modifier.weight(1f)) {
            EventDetailUI(event = event!!, onChangeCover = { ctx, uri ->
                if (authToken.value == null) return@EventDetailUI
                isLoading = true
                sportEventViewModel.putEventCover(authToken.value!!, safeId, ToolsHelper.uriToMultipart(ctx, uri, "file"))
            })
            BottomDialog(type = BottomDialogType.ERROR, show = isConfirmDelete, onDismiss = { isConfirmDelete = false },
                title = "Hapus Event?", message = "Tindakan ini tidak dapat dibatalkan.",
                confirmText = "Ya, Hapus", onConfirm = {
                    isLoading = true
                    uiStateEvent.eventDelete = EventActionUIState.Loading
                    sportEventViewModel.deleteEvent(authToken.value!!, safeId)
                }, cancelText = "Batal", destructiveAction = true)
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun EventDetailUI(event: ResponseSportEventData, onChangeCover: (Context, Uri) -> Unit) {
    var dataFile by remember { mutableStateOf<Uri?>(null) }
    val context  = LocalContext.current
    val statusColor = when (event.status) {
        "berlangsung" -> MaterialTheme.colorScheme.tertiaryContainer
        "selesai"     -> MaterialTheme.colorScheme.secondaryContainer
        else          -> MaterialTheme.colorScheme.primaryContainer
    }
    val statusTextColor = when (event.status) {
        "berlangsung" -> MaterialTheme.colorScheme.onTertiaryContainer
        "selesai"     -> MaterialTheme.colorScheme.onSecondaryContainer
        else          -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri -> dataFile = uri }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(260.dp), Alignment.TopCenter) {
            Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(MaterialTheme.colorScheme.primary))
            Card(Modifier.padding(top = 64.dp).padding(horizontal = 24.dp).fillMaxWidth().height(180.dp)
                .clickable { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(8.dp)) {
                Box(Modifier.fillMaxSize()) {
                    AsyncImage(model = dataFile ?: ToolsHelper.getSportEventImage(event.id, event.updatedAt),
                        contentDescription = null, placeholder = painterResource(R.drawable.img_placeholder),
                        error = painterResource(R.drawable.img_placeholder), contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Box(Modifier.align(Alignment.BottomEnd).padding(12.dp).size(36.dp).shadow(4.dp, CircleShape)
                        .clip(CircleShape).background(MaterialTheme.colorScheme.secondary), Alignment.Center) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        if (dataFile != null) {
            Spacer(Modifier.height(12.dp))
            Button(onClick = { onChangeCover(context, dataFile!!) }, shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp).fillMaxWidth(.6f)) { Text("Simpan Cover Baru", fontWeight = FontWeight.Bold) }
        }
        Spacer(Modifier.height(16.dp))
        Text(event.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp))
        Spacer(Modifier.height(8.dp))
        SuggestionChip(onClick = {}, label = { Text("🏅 ${event.kategori}") })
        Spacer(Modifier.height(8.dp))
        Box(Modifier.clip(RoundedCornerShape(50)).background(statusColor).padding(horizontal = 16.dp, vertical = 6.dp)) {
            Text(event.status.uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = statusTextColor)
        }
        Spacer(Modifier.height(24.dp))
        Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp), shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(20.dp)) {
                DetailRow("Tanggal Event",  event.tanggalEvent.ifEmpty { "-" })
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(.1f))
                DetailRow("Lokasi",         event.lokasi.ifEmpty { "-" })
                HorizontalDivider(Modifier.padding(vertical = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(.1f))
                DetailRow("Penyelenggara",  event.penyelenggara.ifEmpty { "-" })
            }
        }
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp), shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(2.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(20.dp)) {
                Text("Deskripsi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
                Text(event.description.ifEmpty { "-" }, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column(Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}
