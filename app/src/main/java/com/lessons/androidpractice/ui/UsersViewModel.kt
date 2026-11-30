package com.lessons.androidpractice.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lessons.androidpractice.data.ApiInstance
import com.lessons.androidpractice.data.ApiResult
import com.lessons.androidpractice.data.GitHubService
import com.lessons.androidpractice.data.User
import com.lessons.androidpractice.data.safeApiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UiState
{
    object Loading : UiState()
    data class Success(val users: List<User>) : UiState()
    data class Error(val message: String) : UiState()
}

class UsersViewModel : ViewModel()
{
    private val service = ApiInstance.createService(GitHubService::class.java)

    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state

    // How many times in a row loading the list failed
    private val _failedTries = MutableStateFlow(0)
    val failedTries: StateFlow<Int> = _failedTries

    // Login that was tapped and the text shown under it (id + avatarUrl or error)
    private val _selectedLogin = MutableStateFlow<String?>(null)
    val selectedLogin: StateFlow<String?> = _selectedLogin

    private val _details = MutableStateFlow<String?>(null)
    val details: StateFlow<String?> = _details

    fun load()
    {
        _state.value = UiState.Loading
        viewModelScope.launch {
            when (val result = safeApiCall { service.users(perPage = 5) })
            {
                is ApiResult.Success ->
                {
                    _failedTries.value = 0
                    _state.value = UiState.Success(result.data)
                }
                is ApiResult.NetworkError ->
                {
                    _failedTries.value++
                    _state.value = UiState.Error("No network")
                }
                is ApiResult.HttpError ->
                {
                    _failedTries.value++
                    _state.value = UiState.Error("Server error: ${result.code}")
                }
            }
        }
    }

    fun loadUser(login: String)
    {
        _selectedLogin.value = login
        _details.value = "Loading..."
        viewModelScope.launch {
            _details.value = when (val result = safeApiCall { service.user(login) })
            {
                is ApiResult.Success -> "id: ${result.data.id}\navatarUrl: ${result.data.avatarUrl}"
                is ApiResult.NetworkError -> "No network"
                is ApiResult.HttpError -> "Server error: ${result.code}"
            }
        }
    }
}
