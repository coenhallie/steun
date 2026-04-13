package com.steun.ui.screens.home

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.steun.data.model.User
import com.steun.data.repository.AuthRepository
import com.steun.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeScreenModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ScreenModel {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    init {
        screenModelScope.launch {
            val userId = authRepository.awaitCurrentUserId() ?: return@launch
            _user.value = userRepository.getProfile(userId)
        }
    }
}
