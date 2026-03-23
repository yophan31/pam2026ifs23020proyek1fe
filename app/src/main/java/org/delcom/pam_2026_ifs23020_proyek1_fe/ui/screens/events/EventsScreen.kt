package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.events

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import org.delcom.pam_2026_ifs23020_proyek1_fe.R
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.KategoriEnum
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.ResponseSportEventData
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*
import java.util.UUID

val STATUS_OPTIONS = listOf("akan datang", "berlangsung", "selesai")

@Composable
fun EventsScreen(navController: NavHostController, authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    var isLoading        by remember { mutableStateOf(false) }
    var searchQuery      by remember { mutableStateOf(TextFieldValue("")) }
    var selectedStatus   by remember { mutableStateOf<String?>(null) }
    var selectedKategori by remember { mutableStateOf<String?>(null) }
    val listState        = rememberLazyListState()
    var events           by remember { mutableStateOf<List<ResponseSportEventData>>(emptyList()) }
    var authToken        by remember { mutableStateOf<String?>(null) }

    fun fetchEvents() {
        val s = uiStateAuth.auth
        if (s is AuthUIState.Success) {
            isLoading = true; authToken = s.data.authToken
            sportEventViewModel.resetAndGetAllEvents(authToken ?: "", searchQuery.text, selectedStatus, selectedKategori)
        }
    }

    LaunchedEffect(uiStateAuth.auth) {
        when (uiStateAuth.auth) {
            is AuthUIState.Success -> fetchEvents()
            is AuthUIState.Error   -> RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            else -> Unit
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val info  = listState.layoutInfo
            val total = info.totalItemsCount
            val last  = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= (total - 2) && total > 0
        }
    }
    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && uiStateEvent.events !is SportEventsUIState.Loading)
            sportEventViewModel.getAllEvents(authToken ?: "", searchQuery.text, selectedStatus, selectedKategori)
    }

    LaunchedEffect(uiStateEvent.events) {
        if (uiStateEvent.events !is SportEventsUIState.Loading) {
            isLoading = false
            events = if (uiStateEvent.events is SportEventsUIState.Success)
                (uiStateEvent.events as SportEventsUIState.Success).data else emptyList()
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout !is AuthLogoutUIState.Loading)
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
    }

    if (isLoading && events.isEmpty()) { LoadingUI(); return }

    val menuItems = listOf(
        TopAppBarMenuItem("Profile", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Logout",  Icons.AutoMirrored.Filled.Logout, null, onClick = { authViewModel.logout(authToken ?: "") }, isDestructive = true)
    )

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Event Olahraga", showBackButton = false, customMenuItems = menuItems,
            withSearch = true, searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSearchAction = { fetchEvents() })

        LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = selectedStatus == null, onClick = { selectedStatus = null; fetchEvents() }, label = { Text("Semua") }, shape = RoundedCornerShape(50)) }
            items(STATUS_OPTIONS) { status ->
                FilterChip(selected = selectedStatus == status,
                    onClick = { selectedStatus = if (selectedStatus == status) null else status; fetchEvents() },
                    label = { Text(status.replaceFirstChar { it.uppercase() }) }, shape = RoundedCornerShape(50))
            }
        }
        LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = selectedKategori == null, onClick = { selectedKategori = null; fetchEvents() }, label = { Text("Semua Kategori") }, shape = RoundedCornerShape(50)) }
            items(KategoriEnum.entries) { kat ->
                FilterChip(selected = selectedKategori == kat.fullName,
                    onClick = { selectedKategori = if (selectedKategori == kat.fullName) null else kat.fullName; fetchEvents() },
                    label = { Text(kat.shortName) }, shape = RoundedCornerShape(50))
            }
        }

        Box(Modifier.weight(1f)) {
            if (events.isEmpty() && !isLoading) {
                Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.Inbox, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(.5f))
                    Spacer(Modifier.height(16.dp))
                    Text("Belum ada event olahraga.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(state = listState, Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp)) {
                    items(events, key = { it.id.ifEmpty { UUID.randomUUID().toString() } }) { event ->
                        SportEventItemUI(event) { RouteHelper.to(navController, "sport-events/${event.id}") }
                    }
                }
            }
            FloatingActionButton(onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.EventsAdd.path) },
                modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
                shape = RoundedCornerShape(16.dp), containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary) {
                Icon(Icons.Default.Add, "Tambah Event")
            }
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun SportEventItemUI(event: ResponseSportEventData, onOpen: () -> Unit) {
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
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onOpen() },
        shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = ToolsHelper.getSportEventImage(event.id, event.updatedAt), contentDescription = event.title,
                placeholder = painterResource(R.drawable.img_placeholder), error = painterResource(R.drawable.img_placeholder),
                modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(event.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.width(8.dp))
                    Text(event.kategori, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.CalendarToday, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(event.tanggalEvent, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Default.LocationOn, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                    Text(event.lokasi, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(8.dp))
                Box(Modifier.clip(RoundedCornerShape(50)).background(statusColor).padding(horizontal = 10.dp, vertical = 4.dp)) {
                    Text(event.status.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = statusTextColor)
                }
            }
        }
    }
}
