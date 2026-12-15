// Averigua si ya hay una sesión abierta al iniciar la app.
package com.undef.superahorroturina.ui.screens.splash

import androidx.lifecycle.ViewModel
import com.undef.superahorroturina.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    suspend fun isLoggedIn(): Boolean = authRepository.getSessionFlow().first().token.isNotEmpty()
}
