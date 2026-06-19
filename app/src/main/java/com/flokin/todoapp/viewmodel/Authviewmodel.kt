package com.flokin.todoapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flokin.todoapp.repository.AuthRepository
import com.flokin.todoapp.util.Result
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    // Memanggil repository yang sudah kita buat sebelumnya
    private val repo = AuthRepository()

    fun isLoggedIn(): Boolean = repo.isLoggedIn()

    fun login(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        // Menggunakan viewModelScope agar proses berjalan di background (Coroutines)
        viewModelScope.launch {
            when (val result = repo.login(email, pass)) {
                is Result.Success -> onSuccess()
                is Result.Error -> onError(result.message)
            }
        }
    }

    fun register(email: String, pass: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            // Karena UI register hanya meminta email & password, kita set nama default
            val defaultName = email.substringBefore("@")

            when (val result = repo.register(defaultName, email, pass)) {
                is Result.Success -> onSuccess()
                is Result.Error -> onError(result.message)
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        repo.logout()
        onSuccess()
    }
}