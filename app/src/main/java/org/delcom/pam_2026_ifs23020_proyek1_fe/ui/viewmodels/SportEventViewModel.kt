package org.delcom.pam_2026_ifs23020_proyek1_fe.ui.viewmodels

import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.data.*
import org.delcom.pam_2026_ifs23020_proyek1_fe.network.service.ISportEventRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface SportEventsUIState {
    data class Success(val data: List<ResponseSportEventData>) : SportEventsUIState
    data class Error(val message: String) : SportEventsUIState
    object Loading : SportEventsUIState
}

sealed interface SportEventUIState {
    data class Success(val data: ResponseSportEventData) : SportEventUIState
    data class Error(val message: String) : SportEventUIState
    object Loading : SportEventUIState
}

sealed interface EventActionUIState {
    data class Success(val message: String) : EventActionUIState
    data class Error(val message: String) : EventActionUIState
    object Loading : EventActionUIState
}

sealed interface StatsUIState {
    data class Success(val data: ResponseSportEventStatsData) : StatsUIState
    data class Error(val message: String) : StatsUIState
    object Loading : StatsUIState
}

data class UIStateSportEvent(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val stats: StatsUIState = StatsUIState.Loading,
    val events: SportEventsUIState = SportEventsUIState.Loading,
    var event: SportEventUIState = SportEventUIState.Loading,
    var eventAdd: EventActionUIState = EventActionUIState.Loading,
    var eventChange: EventActionUIState = EventActionUIState.Loading,
    var eventDelete: EventActionUIState = EventActionUIState.Loading,
    var eventChangeCover: EventActionUIState = EventActionUIState.Loading,
    var profileChange: EventActionUIState = EventActionUIState.Loading,
    var profileChangePassword: EventActionUIState = EventActionUIState.Loading,
    var profileChangePhoto: EventActionUIState = EventActionUIState.Loading
)

@HiltViewModel
@Keep
class SportEventViewModel @Inject constructor(
    private val repository: ISportEventRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UIStateSportEvent())
    val uiState = _uiState.asStateFlow()

    private var currentPage     = 1
    private var isLastPage      = false
    private var currentStatus: String?   = null
    private var currentKategori: String? = null
    private val currentList     = mutableListOf<ResponseSportEventData>()
    private var isFetching      = false

    fun getProfile(authToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(profile = ProfileUIState.Loading) }
            val result = runCatching { repository.getUserMe(authToken) }.fold(
                onSuccess = { r -> if (r.status == "success") ProfileUIState.Success(r.data!!.user) else ProfileUIState.Error(r.message) },
                onFailure = { ProfileUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(profile = result) }
        }
    }

    fun getStats(authToken: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(stats = StatsUIState.Loading) }
            val result = runCatching { repository.getSportEventStats(authToken) }.fold(
                onSuccess = { r -> if (r.status == "success") StatsUIState.Success(r.data!!.stats) else StatsUIState.Error(r.message) },
                onFailure = { StatsUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(stats = result) }
        }
    }

    fun resetAndGetAllEvents(authToken: String, search: String? = null, status: String? = null, kategori: String? = null) {
        isFetching = false; currentPage = 1; isLastPage = false
        currentStatus = status; currentKategori = kategori
        currentList.clear()
        getAllEvents(authToken, search, status, kategori)
    }

    fun getAllEvents(authToken: String, search: String? = null, status: String? = currentStatus, kategori: String? = currentKategori) {
        if (isLastPage || isFetching) return
        isFetching = true
        if (currentPage == 1) _uiState.update { it.copy(events = SportEventsUIState.Loading) }

        viewModelScope.launch(Dispatchers.IO) {
            val result = runCatching {
                repository.getSportEvents(authToken, search, currentPage, 10, status, kategori)
            }.fold(
                onSuccess = { r ->
                    isFetching = false
                    if (r.status == "success") {
                        val newItems = r.data?.sportEvents ?: emptyList()
                        if (newItems.size < 10) isLastPage = true
                        val unique = newItems.filter { n -> currentList.none { e -> e.id == n.id } }
                        currentList.addAll(unique)
                        currentPage++
                        SportEventsUIState.Success(currentList.toList())
                    } else SportEventsUIState.Error(r.message)
                },
                onFailure = { isFetching = false; SportEventsUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(events = result) }
        }
    }

    fun getEventById(authToken: String, eventId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(event = SportEventUIState.Loading) }
            val result = runCatching { repository.getSportEventById(authToken, eventId) }.fold(
                onSuccess = { r -> if (r.status == "success") SportEventUIState.Success(r.data!!.sportEvent) else SportEventUIState.Error(r.message) },
                onFailure = { SportEventUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(event = result) }
        }
    }

    fun postEvent(authToken: String, title: String, description: String, kategori: String, tanggalEvent: String, lokasi: String, status: String, penyelenggara: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(eventAdd = EventActionUIState.Loading) }
            val result = runCatching {
                repository.postSportEvent(authToken, RequestSportEvent(title, description, kategori, tanggalEvent, lokasi, status, penyelenggara))
            }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(eventAdd = result) }
        }
    }

    fun putEvent(authToken: String, eventId: String, title: String, description: String, kategori: String, tanggalEvent: String, lokasi: String, status: String, penyelenggara: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(eventChange = EventActionUIState.Loading) }
            val result = runCatching {
                repository.putSportEvent(authToken, eventId, RequestSportEvent(title, description, kategori, tanggalEvent, lokasi, status, penyelenggara))
            }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(eventChange = result) }
        }
    }

    fun putEventCover(authToken: String, eventId: String, file: MultipartBody.Part) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(eventChangeCover = EventActionUIState.Loading) }
            val result = runCatching { repository.putSportEventCover(authToken, eventId, file) }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(eventChangeCover = result) }
        }
    }

    fun deleteEvent(authToken: String, eventId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(eventDelete = EventActionUIState.Loading) }
            val result = runCatching { repository.deleteSportEvent(authToken, eventId) }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(eventDelete = result) }
        }
    }

    fun putUserMe(authToken: String, name: String, username: String, about: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(profileChange = EventActionUIState.Loading) }
            val result = runCatching { repository.putUserMe(authToken, RequestUserChange(name, username, about)) }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(profileChange = result) }
        }
    }

    fun putUserMePassword(authToken: String, oldPassword: String, newPassword: String) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(profileChangePassword = EventActionUIState.Loading) }
            val result = runCatching { repository.putUserMePassword(authToken, RequestUserChangePassword(oldPassword, newPassword)) }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(profileChangePassword = result) }
        }
    }

    fun putUserMePhoto(authToken: String, file: MultipartBody.Part) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(profileChangePhoto = EventActionUIState.Loading) }
            val result = runCatching { repository.putUserMePhoto(authToken, file) }.fold(
                onSuccess = { r -> if (r.status == "success") EventActionUIState.Success(r.message) else EventActionUIState.Error(r.message) },
                onFailure = { EventActionUIState.Error(it.message ?: "Unknown error") }
            )
            _uiState.update { it.copy(profileChangePhoto = result) }
        }
    }
}
