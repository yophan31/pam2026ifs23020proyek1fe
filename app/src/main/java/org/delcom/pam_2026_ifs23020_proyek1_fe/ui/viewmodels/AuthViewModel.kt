package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.service.ISportEventRepository
import org.delcom.pam_2026_ifs23020_proyek1_fe.prefs.AuthTokenPref
import javax.inject.Inject

sealed interface AuthUIState {
    data class Success(val data: ResponseAuthLogin) : AuthUIState
    data class Error(val message: String) : AuthUIState
    object Loading : AuthUIState
}

sealed interface AuthActionUIState {
    data class Success(val message: String) : AuthActionUIState
    data class Error(val message: String) : AuthActionUIState
    object Loading : AuthActionUIState
}

sealed interface AuthLogoutUIState {
    data class Success(val message: String) : AuthLogoutUIState
    data class Error(val message: String) : AuthLogoutUIState
    object Loading : AuthLogoutUIState
}

data class UIStateAuth(
    val auth: AuthUIState = AuthUIState.Loading,
    var authRegister: AuthActionUIState = AuthActionUIState.Loading,
    var authLogout: AuthLogoutUIState = AuthLogoutUIState.Loading,
    var authRefreshToken: AuthActionUIState = AuthActionUIState.Loading,
)

@HiltViewModel
@Keep
class AuthViewModel @Inject constructor(
    private val repository: ISportEventRepository,
    private val authTokenPref: AuthTokenPref
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateAuth())
    val uiState = _uiState.asStateFlow()

    init { loadTokenFromPreferences() }

    fun register(name: String, username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(authRegister = AuthActionUIState.Loading) }
            val result = runCatching {
                repository.postRegister(RequestAuthRegister(name, username, password))
            }.fold(
                onSuccess = { r ->
                    if (r.status == "success") AuthActionUIState.Success(r.data?.userId ?: "")
                    else AuthActionUIState.Error(r.message)
                },
                onFailure = { AuthActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(authRegister = result) }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            val result = runCatching {
                repository.postLogin(RequestAuthLogin(username, password))
            }.fold(
                onSuccess = { r ->
                    if (r.status == "success" && r.data != null) {
                        authTokenPref.saveTokens(r.data.authToken, r.data.refreshToken)
                        AuthUIState.Success(r.data)
                    } else AuthUIState.Error(r.message)
                },
                onFailure = { AuthUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(auth = result) }
        }
    }

    fun logout(authToken: String) {
        viewModelScope.launch {
            authTokenPref.clearTokens()
            _uiState.update { it.copy(authLogout = AuthLogoutUIState.Loading) }
            val result = runCatching {
                repository.postLogout(RequestAuthLogout(authToken))
            }.fold(
                onSuccess = { r ->
                    if (r.status == "success") AuthLogoutUIState.Success(r.message)
                    else AuthLogoutUIState.Error(r.message)
                },
                onFailure = { AuthLogoutUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(authLogout = result) }
        }
    }

    fun refreshToken(authToken: String, refreshToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading, authRefreshToken = AuthActionUIState.Loading) }
            var newAuth: AuthUIState = AuthUIState.Loading
            var newRefresh: AuthActionUIState = AuthActionUIState.Loading
            runCatching {
                repository.postRefreshToken(RequestAuthRefreshToken(authToken, refreshToken))
            }.fold(
                onSuccess = { r ->
                    if (r.status == "success" && r.data != null) {
                        authTokenPref.saveTokens(r.data.authToken, r.data.refreshToken)
                        newAuth    = AuthUIState.Success(r.data)
                        newRefresh = AuthActionUIState.Success(r.message)
                    } else {
                        newAuth    = AuthUIState.Error(r.message)
                        newRefresh = AuthActionUIState.Error(r.message)
                    }
                },
                onFailure = {
                    newAuth    = AuthUIState.Error(it.message ?: "Unknown error")
                    newRefresh = AuthActionUIState.Error(it.message ?: "Unknown error")
                }
            )
            _uiState.update { it.copy(auth = newAuth, authRefreshToken = newRefresh) }
        }
    }

    fun loadTokenFromPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(auth = AuthUIState.Loading) }
            combine(authTokenPref.getAuthToken(), authTokenPref.getRefreshToken()) { auth, refresh ->
                if (auth.isNullOrEmpty() || refresh.isNullOrEmpty())
                    AuthUIState.Error("Token tidak tersedia")
                else
                    AuthUIState.Success(ResponseAuthLogin(authToken = auth, refreshToken = refresh))
            }.collect { state ->
                _uiState.update { it.copy(auth = state) }
            }
        }
    }
}
