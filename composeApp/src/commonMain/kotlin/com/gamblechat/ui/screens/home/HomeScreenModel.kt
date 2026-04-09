package com.gamblechat.ui.screens.home

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.gamblechat.data.model.User
import com.gamblechat.data.repository.AuthRepository
import com.gamblechat.data.repository.UserRepository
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
