package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens.auth

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.SuspendHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.LoadingUI
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*

@Composable
fun AuthLoginScreen(navController: NavHostController, snackbarHost: SnackbarHostState, authViewModel: AuthViewModel) {
    val uiState      by authViewModel.uiState.collectAsState()
    var isProcessing by remember { mutableStateOf(false) }

    val onLogin: (String, String) -> Unit = lambda@{ username, password ->
        if (isProcessing) return@lambda
        if (username.isEmpty() || password.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Username dan password tidak boleh kosong")
            }
            return@lambda
        }
        isProcessing = true
        authViewModel.login(username, password)
    }

    LaunchedEffect(uiState.auth) {
        if (!isProcessing) return@LaunchedEffect
        when (val s = uiState.auth) {
            is AuthUIState.Error   -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isProcessing = false }
            is AuthUIState.Success -> RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
            else -> Unit
        }
    }

    Scaffold { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = MaterialTheme.colorScheme.background) {
            if (isProcessing) LoadingUI() else LoginUI(navController, onLogin)
        }
    }
}

@Composable
private fun LoginUI(navController: NavHostController, onLogin: (String, String) -> Unit) {
    var username        by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager    = LocalFocusManager.current

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(200.dp).background(
            Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(.1f), MaterialTheme.colorScheme.background))))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(60.dp))
            Box(Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) {
                Icon(Icons.Default.SportsSoccer, null, Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(24.dp))
            Text("Event Olahraga", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Masuk ke akun Anda", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(24.dp)) {
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = MaterialTheme.colorScheme.primary)
                        }},
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onLogin(username, password) }))
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { onLogin(username, password) }, Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp), enabled = username.isNotEmpty() && password.isNotEmpty()) {
                        Text("Masuk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = { RouteHelper.to(navController, ConstHelper.RouteNames.AuthRegister.path) },
                        Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)) {
                        Text("Daftar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
fun AuthRegisterScreen(navController: NavHostController, snackbarHost: SnackbarHostState, authViewModel: AuthViewModel) {
    val uiState      by authViewModel.uiState.collectAsState()
    var isProcessing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { uiState.authRegister = AuthActionUIState.Loading }

    val onRegister: (String, String, String) -> Unit = lambda@{ name, username, password ->
        if (isProcessing) return@lambda
        if (name.isEmpty() || username.isEmpty() || password.isEmpty()) {
            CoroutineScope(Dispatchers.Main).launch {
                SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, "Semua field harus diisi")
            }
            return@lambda
        }
        isProcessing = true
        authViewModel.register(name, username, password)
    }

    LaunchedEffect(uiState.authRegister) {
        if (!isProcessing) return@LaunchedEffect
        when (val s = uiState.authRegister) {
            is AuthActionUIState.Error   -> { SuspendHelper.showSnackBar(snackbarHost, SuspendHelper.SnackBarType.ERROR, s.message); isProcessing = false }
            is AuthActionUIState.Success -> RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
            else -> Unit
        }
    }

    Scaffold { padding ->
        Surface(Modifier.fillMaxSize().padding(padding), color = MaterialTheme.colorScheme.background) {
            if (isProcessing) LoadingUI() else RegisterUI(onRegister)
        }
    }
}

@Composable
private fun RegisterUI(onRegister: (String, String, String) -> Unit) {
    var name            by remember { mutableStateOf("") }
    var username        by remember { mutableStateOf("") }
    var password        by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager    = LocalFocusManager.current

    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxWidth().height(200.dp).background(
            Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary.copy(.1f), MaterialTheme.colorScheme.background))))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(60.dp))
            Box(Modifier.size(100.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), Alignment.Center) {
                Icon(Icons.Default.SportsSoccer, null, Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(24.dp))
            Text("Buat Akun", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Lengkapi data-data berikut", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(32.dp))
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(8.dp), shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(24.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap") },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.primary) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null, tint = MaterialTheme.colorScheme.primary)
                        }},
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus(); onRegister(name, username, password) }))
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = { onRegister(name, username, password) }, Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp), enabled = name.isNotEmpty() && username.isNotEmpty() && password.isNotEmpty()) {
                        Text("Daftar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
