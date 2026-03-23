package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper

// ── Bottom Nav ────────────────────────────────────────────────────────────────

sealed class MenuBottomNav(val route: String, val title: String, val icon: ImageVector, val iconActive: ImageVector) {
    object Home   : MenuBottomNav(ConstHelper.RouteNames.Home.path,   "Home",   Icons.Outlined.Home,         Icons.Filled.Home)
    object Events : MenuBottomNav(ConstHelper.RouteNames.Events.path, "Event",  Icons.Outlined.SportsSoccer, Icons.Filled.SportsSoccer)
    object Profile: MenuBottomNav(ConstHelper.RouteNames.Profile.path,"Profil", Icons.Outlined.Person,       Icons.Filled.Person)
}

@Composable
fun BottomNavComponent(navController: NavHostController) {
    val items        = listOf(MenuBottomNav.Home, MenuBottomNav.Events, MenuBottomNav.Profile)
    val currentRoute = navController.currentDestination?.route

    Surface(
        modifier = Modifier.fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, modifier = Modifier.height(80.dp), tonalElevation = 0.dp) {
            items.forEach { screen ->
                val selected      = currentRoute?.contains(screen.route) == true
                val animatedHeight by animateDpAsState(if (selected) 46.dp else 40.dp, label = "h")
                NavigationBarItem(
                    selected = selected,
                    onClick  = { RouteHelper.to(navController, screen.route, true) },
                    icon = {
                        Box(Modifier.size(width = 64.dp, height = animatedHeight), Alignment.Center) {
                            if (selected) Box(Modifier.matchParentSize().clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(.4f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(.2f), RoundedCornerShape(16.dp)))
                            Icon(if (selected) screen.iconActive else screen.icon, screen.title, Modifier.size(28.dp),
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    alwaysShowLabel = false,
                    colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent)
                )
            }
        }
    }
}

// ── Top App Bar ───────────────────────────────────────────────────────────────

data class TopAppBarMenuItem(
    val text: String, val icon: ImageVector,
    val route: String? = null, val onClick: (() -> Unit)? = null,
    val isDestructive: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarComponent(
    navController: NavHostController,
    title: String = "Home",
    showBackButton: Boolean = true,
    showMenu: Boolean = true,
    customMenuItems: List<TopAppBarMenuItem>? = null,
    onBackClick: (() -> Unit)? = null,
    elevation: Int = 8,
    withSearch: Boolean = false,
    searchQuery: TextFieldValue = TextFieldValue(""),
    onSearchQueryChange: (TextFieldValue) -> Unit = {},
    onSearchAction: () -> Unit = {}
) {
    var expanded   by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    val menuItems = customMenuItems ?: listOf(TopAppBarMenuItem("Profile", Icons.Filled.Person, ConstHelper.RouteNames.Profile.path))

    Surface(
        modifier = Modifier.fillMaxWidth()
            .shadow(elevation.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)),
        color = MaterialTheme.colorScheme.primary
    ) {
        TopAppBar(
            modifier = Modifier.padding(horizontal = 4.dp),
            title = {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    if (showBackButton && !isSearching) {
                        Card(Modifier.size(40.dp).clip(CircleShape),
                            colors = CardDefaults.cardColors(containerColor = Color.White.copy(.2f)),
                            onClick = { onBackClick?.invoke() ?: RouteHelper.back(navController) }) {
                            Box(Modifier.fillMaxSize(), Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                        Spacer(Modifier.width(16.dp))
                    }
                    if (isSearching) {
                        Box(Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(50))
                            .background(Color.White.copy(.2f)), Alignment.CenterStart) {
                            TextField(value = searchQuery, onValueChange = onSearchQueryChange,
                                placeholder = { Text("Cari event...", color = MaterialTheme.colorScheme.onPrimary.copy(.7f)) },
                                singleLine = true, modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
                                colors = TextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onPrimary,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    cursorColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    } else {
                        Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                actionIconContentColor = MaterialTheme.colorScheme.onPrimary),
            actions = {
                if (isSearching) {
                    IconButton(onClick = { isSearching = false; onSearchQueryChange(TextFieldValue("")); onSearchAction() }) {
                        Icon(Icons.Filled.Close, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                } else {
                    if (withSearch) IconButton(onClick = { isSearching = true }) {
                        Icon(Icons.Filled.Search, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    if (showMenu) Box {
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Filled.MoreVert, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false },
                            containerColor = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(16.dp)) {
                            menuItems.forEachIndexed { i, item ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(item.icon, null, Modifier.size(20.dp),
                                                tint = if (item.isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text(item.text,
                                                color = if (item.isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (item.isDestructive) FontWeight.Bold else FontWeight.Medium)
                                        }
                                    },
                                    onClick = { expanded = false; item.route?.let { RouteHelper.to(navController, it) }; item.onClick?.invoke() }
                                )
                                if (i == menuItems.size - 2 && menuItems.last().isDestructive)
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(.3f))
                            }
                        }
                    }
                }
            }
        )
    }
}

// ── Snackbar ──────────────────────────────────────────────────────────────────

@Composable
fun CustomSnackbar(snackbarData: SnackbarData, onDismiss: () -> Unit) {
    val parts   = snackbarData.visuals.message.split("|", limit = 2)
    val type    = parts.getOrNull(0) ?: "info"
    val message = parts.getOrNull(1) ?: snackbarData.visuals.message
    val (icon, iconColor, bgColor) = when (type) {
        "error"   -> Triple(Icons.Default.Error,       Color(0xFFFA896B), Color(0xFFFFF1ED))
        "success" -> Triple(Icons.Default.CheckCircle, Color(0xFF13DEB9), Color(0xFFE2FBF7))
        "warning" -> Triple(Icons.Default.Warning,     Color(0xFFFFAE1F), Color(0xFFFFF5E3))
        else      -> Triple(Icons.Default.Info,        Color(0xFF539BFF), Color(0xFFEAF3FF))
    }
    Surface(color = bgColor, shape = RoundedCornerShape(16.dp), shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp)) {
            Icon(icon, null, tint = iconColor)
            Spacer(Modifier.width(12.dp))
            Text(message, color = Color(0xFF383A42), style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, null, tint = Color(0xFF383A42).copy(.7f))
            }
        }
    }
}

// ── Loading UI ────────────────────────────────────────────────────────────────

@Composable
fun LoadingUI() {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background.copy(.85f)), Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp), strokeWidth = 4.dp)
    }
}

// ── Status Card ───────────────────────────────────────────────────────────────

@Composable
fun StatusCard(title: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(modifier = modifier.padding(4.dp), shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 4.dp)) {
            Box(Modifier.size(42.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer.copy(.6f)), Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

// ── Bottom Dialog ─────────────────────────────────────────────────────────────

enum class BottomDialogType { INFO, SUCCESS, WARNING, ERROR }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomDialog(
    show: Boolean, onDismiss: () -> Unit, title: String, message: String,
    confirmText: String = "OK", onConfirm: () -> Unit,
    cancelText: String? = null, onCancel: () -> Unit = onDismiss,
    type: BottomDialogType = BottomDialogType.INFO, destructiveAction: Boolean = false
) {
    if (!show) return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            val (icon, iconColor, iconBg) = when (type) {
                BottomDialogType.SUCCESS -> Triple(Icons.Filled.CheckCircle, MaterialTheme.colorScheme.tertiary,   MaterialTheme.colorScheme.tertiaryContainer)
                BottomDialogType.WARNING -> Triple(Icons.Filled.Warning,     MaterialTheme.colorScheme.secondary,  MaterialTheme.colorScheme.secondaryContainer)
                BottomDialogType.ERROR   -> Triple(Icons.Filled.Error,       MaterialTheme.colorScheme.error,      MaterialTheme.colorScheme.errorContainer)
                else                     -> Triple(Icons.Filled.Info,        MaterialTheme.colorScheme.primary,    MaterialTheme.colorScheme.primaryContainer)
            }
            Spacer(Modifier.height(8.dp))
            Box(Modifier.size(56.dp).clip(CircleShape).background(iconBg), Alignment.Center) {
                Icon(icon, null, tint = iconColor, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            Spacer(Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (cancelText != null) OutlinedButton(onClick = { onCancel(); onDismiss() }, Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text(cancelText) }
                Button(onClick = { onConfirm(); onDismiss() },
                    modifier = if (cancelText == null) Modifier.fillMaxWidth() else Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (destructiveAction) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        contentColor   = if (destructiveAction) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary
                    )) { Text(confirmText, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
