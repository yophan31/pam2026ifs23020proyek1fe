package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*

@Composable
fun HomeScreen(navController: NavHostController, authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    var isLoading    by remember { mutableStateOf(false) }
    var isFreshToken by remember { mutableStateOf(false) }
    var authToken    by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (isLoading) return@LaunchedEffect
        isLoading = true; isFreshToken = true
        uiStateAuth.authLogout = AuthLogoutUIState.Loading
        authViewModel.loadTokenFromPreferences()
    }

    LaunchedEffect(authToken) {
        authToken?.let { sportEventViewModel.getStats(it); sportEventViewModel.getProfile(it) }
    }

    LaunchedEffect(uiStateAuth.auth) {
        if (!isLoading) return@LaunchedEffect
        when {
            uiStateAuth.auth is AuthUIState.Success && isFreshToken -> {
                val d = (uiStateAuth.auth as AuthUIState.Success).data
                authViewModel.refreshToken(d.authToken, d.refreshToken); isFreshToken = false
            }
            uiStateAuth.auth is AuthUIState.Success && uiStateAuth.authRefreshToken is AuthActionUIState.Success -> {
                val t = (uiStateAuth.auth as AuthUIState.Success).data.authToken
                if (authToken != t) authToken = t
                isLoading = false
            }
            uiStateAuth.auth !is AuthUIState.Loading && uiStateAuth.auth !is AuthUIState.Success ->
                authViewModel.logout("")
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout !is AuthLogoutUIState.Loading)
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
    }

    if (isLoading || authToken == null || isFreshToken) { LoadingUI(); return }

    val menuItems = listOf(
        TopAppBarMenuItem("Profile", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path),
        TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null, onClick = { authViewModel.logout(authToken ?: "") }, isDestructive = true)
    )

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Beranda", showBackButton = false, customMenuItems = menuItems)
        Box(Modifier.weight(1f)) {
            HomeUI(uiStateEvent.stats, uiStateEvent.profile,
                onNavigateToAdd    = { RouteHelper.to(navController, ConstHelper.RouteNames.EventsAdd.path) },
                onNavigateToEvents = { RouteHelper.to(navController, ConstHelper.RouteNames.Events.path) })
        }
        BottomNavComponent(navController)
    }
}

@Composable
fun HomeUI(statsState: StatsUIState, profileState: ProfileUIState, onNavigateToAdd: () -> Unit, onNavigateToEvents: () -> Unit) {
    val userName = if (profileState is ProfileUIState.Success) profileState.data.name else "Pengguna"

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Halo, $userName! 👋", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 4.dp))
        Text("Ringkasan event olahraga yang kamu kelola.", style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 24.dp))

        Card(Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(16.dp)) {
                Text("📊 Statistik Event", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp))
                when (statsState) {
                    is StatsUIState.Loading -> Box(Modifier.fillMaxWidth().height(100.dp), Alignment.Center) { CircularProgressIndicator() }
                    is StatsUIState.Error   -> Text(statsState.message, color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(16.dp))
                    is StatsUIState.Success -> {
                        val s = statsState.data
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            StatusCard("Total",       s.total.toString(),       Icons.AutoMirrored.Filled.List, Modifier.weight(1f))
                            StatusCard("Akan Datang", s.akanDatang.toString(),  Icons.Default.Schedule,        Modifier.weight(1f))
                            StatusCard("Berlangsung", s.berlangsung.toString(), Icons.Default.PlayCircle,      Modifier.weight(1f))
                            StatusCard("Selesai",     s.selesai.toString(),     Icons.Default.CheckCircle,     Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Aksi Cepat", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = onNavigateToAdd, Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Buat Baru", fontWeight = FontWeight.SemiBold)
            }
            Button(onClick = onNavigateToEvents, Modifier.weight(1f).height(52.dp), shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary, contentColor = MaterialTheme.colorScheme.onSecondary)) {
                Text("Daftar Event", fontWeight = FontWeight.SemiBold); Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}
