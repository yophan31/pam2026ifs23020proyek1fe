package org.delcom.pam_2026_ifs23020_proyek1_fe.helper

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object SuspendHelper {
    enum class SnackBarType(val title: String) {
        ERROR("error"), SUCCESS("success"), INFO("info"), WARNING("warning")
    }
    suspend fun showSnackBar(snackbarHost: SnackbarHostState, type: SnackBarType, message: String) {
        coroutineScope {
            launch { snackbarHost.showSnackbar("${type.title}|$message", "Close", duration = SnackbarDuration.Indefinite) }
            launch { delay(5_000); snackbarHost.currentSnackbarData?.dismiss() }
        }
    }
}
