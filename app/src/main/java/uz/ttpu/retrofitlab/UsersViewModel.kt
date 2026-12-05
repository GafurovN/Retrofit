package uz.ttpu.retrofitlab

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Loading: UiState
    data class Success(val users: List<User>): UiState
    data class Error(val message: String): UiState
}

class UsersViewModel : ViewModel() {
    private val api = ApiInstance.createService(GitHubService::class.java)
    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users = _users.asStateFlow()
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state = _state.asStateFlow()
    private val _detail = MutableStateFlow<User?>(null)
    val detail = _detail.asStateFlow()
    private val _detailError = MutableStateFlow<String?>(null)
    val detailError = _detailError.asStateFlow()
    private val _attempts = MutableStateFlow(0)
    val attempts = _attempts.asStateFlow()
    private val _detailBusy = MutableStateFlow(false)
    val detailBusy = _detailBusy.asStateFlow()
    private var started = false
    private var busy = false
    private var failedLogin: String? = null

    fun load() {
        if (started) return
        started = true
        fetchList()
    }
    private fun fetchList() {
        if (busy) return
        busy = true
        failedLogin = null
        _detail.value = null
        _detailError.value = null
        _state.value = UiState.Loading
        viewModelScope.launch {
            try {
                when (val result = safeApiCall { api.users(5) }) {
                    is ApiResult.Success -> {
                        _users.value = result.data
                        _attempts.value = 0
                        _state.value = UiState.Success(result.data)
                    }
                    else -> {
                        _attempts.value = (_attempts.value + 1).coerceAtMost(3)
                        _state.value = UiState.Error(result.errorMessage())
                    }
                }
            } finally { busy = false }
        }
    }
    fun select(login: String) {
        if (busy || _detailBusy.value) return
        _detailBusy.value = true
        _detail.value = null
        _detailError.value = null
        failedLogin = null
        viewModelScope.launch {
            try {
                when (val result = safeApiCall { api.user(login) }) {
                    is ApiResult.Success -> {
                        _detail.value = result.data
                        _attempts.value = 0
                    }
                    else -> {
                        failedLogin = login
                        _detailError.value = result.errorMessage()
                        _attempts.value = (_attempts.value + 1).coerceAtMost(3)
                    }
                }
            } finally { _detailBusy.value = false }
        }
    }
    fun retry() {
        if (_attempts.value >= 3) return
        val login = failedLogin
        if (login == null) fetchList() else select(login)
    }
    // Called after returning from Wi-Fi settings so the user can try again.
    fun allowRecovery() { _attempts.value = 0 }
    fun refresh() {
        if (_detailBusy.value) return
        _attempts.value = 0
        fetchList()
    }
}
