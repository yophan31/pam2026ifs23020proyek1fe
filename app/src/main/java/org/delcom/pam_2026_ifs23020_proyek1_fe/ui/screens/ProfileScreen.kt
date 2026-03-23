package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.delcom.pam_2026_ifs23020_proyek1_fe.R
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ConstHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.RouteHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.helper.ToolsHelper
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.ResponseUserData
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.components.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels.*
import java.io.File
import java.io.FileOutputStream

@Composable
fun ProfileScreen(navController: NavHostController, authViewModel: AuthViewModel, sportEventViewModel: SportEventViewModel) {
    val uiStateAuth  by authViewModel.uiState.collectAsState()
    val uiStateEvent by sportEventViewModel.uiState.collectAsState()
    val context      = LocalContext.current
    var isLoading    by remember { mutableStateOf(false) }
    var profile      by remember { mutableStateOf<ResponseUserData?>(null) }
    var authToken    by remember { mutableStateOf<String?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showPwdDialog  by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        uri?.let {
            val filePart = getMultipartFromUri(context, it)
            if (filePart != null && authToken != null) sportEventViewModel.putUserMePhoto(authToken!!, filePart)
            else Toast.makeText(context, "Gagal memproses gambar", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        if (uiStateAuth.auth !is AuthUIState.Success) { RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true); return@LaunchedEffect }
        authToken = (uiStateAuth.auth as AuthUIState.Success).data.authToken
        if (uiStateEvent.profile is ProfileUIState.Success) { profile = (uiStateEvent.profile as ProfileUIState.Success).data; isLoading = false; return@LaunchedEffect }
        sportEventViewModel.getProfile(authToken ?: "")
    }

    LaunchedEffect(uiStateEvent.profile) {
        if (uiStateEvent.profile !is ProfileUIState.Loading) {
            isLoading = false
            if (uiStateEvent.profile is ProfileUIState.Success) profile = (uiStateEvent.profile as ProfileUIState.Success).data
            else RouteHelper.to(navController, ConstHelper.RouteNames.Home.path, true)
        }
    }

    LaunchedEffect(uiStateEvent.profileChange, uiStateEvent.profileChangePassword, uiStateEvent.profileChangePhoto) {
        listOf(uiStateEvent.profileChange, uiStateEvent.profileChangePassword, uiStateEvent.profileChangePhoto).forEach { state ->
            if (state is EventActionUIState.Success) {
                Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                uiStateEvent.profileChange = EventActionUIState.Loading
                uiStateEvent.profileChangePassword = EventActionUIState.Loading
                uiStateEvent.profileChangePhoto = EventActionUIState.Loading
                sportEventViewModel.getProfile(authToken ?: "")
            } else if (state is EventActionUIState.Error) {
                Toast.makeText(context, "Error: ${state.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout !is AuthLogoutUIState.Loading)
            RouteHelper.to(navController, ConstHelper.RouteNames.AuthLogin.path, true)
    }

    if (isLoading || profile == null) { LoadingUI(); return }

    val menuItems = listOf(TopAppBarMenuItem("Logout", Icons.AutoMirrored.Filled.Logout, null,
        onClick = { authViewModel.logout(authToken ?: "") }, isDestructive = true))

    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
        TopAppBarComponent(navController, "Profil Saya", showBackButton = false, customMenuItems = menuItems, elevation = 0)
        Box(Modifier.weight(1f)) {
            ProfileUI(profile = profile!!,
                onEditPhotoClick = { photoPickerLauncher.launch(ActivityResultContracts.PickVisualMedia.ImageOnly.let {
                    androidx.activity.result.PickVisualMediaRequest(it) }) },
                onEditProfileClick  = { showEditDialog = true },
                onEditPasswordClick = { showPwdDialog = true })
        }
        BottomNavComponent(navController)
    }

    if (showEditDialog) {
        var inputName     by remember { mutableStateOf(profile!!.name) }
        var inputUsername by remember { mutableStateOf(profile!!.username) }
        var inputAbout    by remember { mutableStateOf(profile!!.about ?: "") }
        AlertDialog(onDismissRequest = { showEditDialog = false }, title = { Text("Edit Profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = inputName, onValueChange = { inputName = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inputUsername, onValueChange = { inputUsername = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = inputAbout, onValueChange = { inputAbout = it }, label = { Text("Bio") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                }
            },
            confirmButton = { Button(onClick = { sportEventViewModel.putUserMe(authToken ?: "", inputName, inputUsername, inputAbout.ifBlank { null }); showEditDialog = false; isLoading = true }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Batal") } })
    }

    if (showPwdDialog) {
        var oldPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showPwdDialog = false }, title = { Text("Ubah Kata Sandi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = oldPwd, onValueChange = { oldPwd = it }, label = { Text("Sandi Lama") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = newPwd, onValueChange = { newPwd = it }, label = { Text("Sandi Baru") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = { Button(onClick = { sportEventViewModel.putUserMePassword(authToken ?: "", oldPwd, newPwd); showPwdDialog = false; isLoading = true }) { Text("Ubah") } },
            dismissButton = { TextButton(onClick = { showPwdDialog = false }) { Text("Batal") } })
    }
}

@Composable
fun ProfileUI(profile: ResponseUserData, onEditPhotoClick: () -> Unit, onEditProfileClick: () -> Unit, onEditPasswordClick: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(260.dp), Alignment.TopCenter) {
            Box(Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp))
                .background(MaterialTheme.colorScheme.primary))
            Box(Modifier.padding(top = 90.dp).size(140.dp), Alignment.BottomEnd) {
                AsyncImage(model = ToolsHelper.getUserImage(profile.id) + "?t=${System.currentTimeMillis()}",
                    contentDescription = null, placeholder = painterResource(R.drawable.img_placeholder),
                    error = painterResource(R.drawable.img_placeholder), contentScale = ContentScale.Crop,
                    modifier = Modifier.size(140.dp).clip(CircleShape).background(Color.White)
                        .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        .shadow(8.dp, CircleShape).clickable { onEditPhotoClick() })
                Box(Modifier.size(40.dp).offset(x = (-4).dp, y = (-4).dp).shadow(4.dp, CircleShape)
                    .clip(CircleShape).background(MaterialTheme.colorScheme.secondary).clickable { onEditPhotoClick() }, Alignment.Center) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Text(profile.name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("@${profile.username}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium, modifier = Modifier.padding(top = 4.dp))
        if (!profile.about.isNullOrBlank()) {
            Text("\"${profile.about}\"", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 16.dp, start = 32.dp, end = 32.dp))
        }
        Spacer(Modifier.height(32.dp))
        Card(Modifier.fillMaxWidth().padding(horizontal = 24.dp), shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(2.dp)) {
            Column(Modifier.padding(vertical = 8.dp)) {
                Row(Modifier.fillMaxWidth().clickable { onEditProfileClick() }.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Edit Informasi Profil", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(.2f))
                Row(Modifier.fillMaxWidth().clickable { onEditPasswordClick() }.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Ubah Kata Sandi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}

fun getMultipartFromUri(context: Context, uri: Uri): MultipartBody.Part? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val tempFile    = File.createTempFile("profile_", ".jpg", context.cacheDir)
        FileOutputStream(tempFile).use { out -> inputStream.copyTo(out) }
        inputStream.close()
        val reqFile = tempFile.asRequestBody("image/*".toMediaTypeOrNull())
        MultipartBody.Part.createFormData("file", tempFile.name, reqFile)
    } catch (e: Exception) { e.printStackTrace(); null }
}
