package com.example.officemind.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.officemind.domain.repository.AuthRepository
import com.example.officemind.utils.Strings
import com.example.officemind.utils.Validators
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    fun signIn(email: String, password: String) {
        if (!Validators.isValidEmail(email)) {
            _state.value = AuthState.Error(Strings.ERR_INVALID_EMAIL)
            return
        }
        if (!Validators.isValidPassword(password)) {
            _state.value = AuthState.Error(Strings.ERR_INVALID_PASSWORD)
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            repo.signIn(email, password).fold(
                onSuccess = { _state.value = AuthState.Success },
                onFailure = { e -> _state.value = AuthState.Error(String.format(Strings.ERR_SIGN_IN_FAILED, e.localizedMessage)) }
            )
        }
    }

    fun signUp(email: String, password: String) {
        if (!Validators.isValidEmail(email)) {
            _state.value = AuthState.Error(Strings.ERR_INVALID_EMAIL)
            return
        }
        if (!Validators.isValidPassword(password)) {
            _state.value = AuthState.Error(Strings.ERR_INVALID_PASSWORD)
            return
        }

        viewModelScope.launch {
            _state.value = AuthState.Loading
            repo.signUp(email, password).fold(
                onSuccess = { _state.value = AuthState.Success },
                onFailure = { e -> _state.value = AuthState.Error(e.localizedMessage ?: Strings.ERR_SIGN_UP_FAILED) }
            )
        }
    }

    fun logout() {
        repo.logout()
    }

    fun isUserLoggedIn(): Boolean {
        return repo.isLoggedIn()
    }

}
