package com.steun.ui.screens.profile

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import com.steun.data.model.AvailabilitySchedule
import com.steun.data.model.User
import com.steun.data.repository.AuthRepository
import com.steun.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProfileState(
    val user: User? = null,
    val availabilitySchedule: List<AvailabilitySchedule> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSigningOut: Boolean = false,
    val isEditingQuickTags: Boolean = false,
    val editingTagText: String = "",
    val isSavingTags: Boolean = false,
    val isEditingPhone: Boolean = false,
    val editingPhoneText: String = "",
    val isSavingPhone: Boolean = false,
    val isEditingSosMessage: Boolean = false,
    val editingSosMessageText: String = "",
    val isSavingSosMessage: Boolean = false,
    val isUploadingAvatar: Boolean = false,
)

class ProfileScreenModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ScreenModel {

    companion object {
        const val MAX_CUSTOM_TAGS = 5
    }

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        _state.value = _state.value.copy(isLoading = true, error = null)

        screenModelScope.launch {
            try {
                val userId = authRepository.awaitCurrentUserId() ?: return@launch
                val user = userRepository.getProfile(userId)
                val schedule = userRepository.getAvailabilitySchedule(userId)
                _state.value = _state.value.copy(
                    user = user,
                    availabilitySchedule = schedule,
                    isLoading = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load profile",
                )
            }
        }
    }

    fun toggleEditQuickTags() {
        if (_state.value.isEditingQuickTags && _state.value.editingTagText.isNotBlank()) {
            addCustomTag()
        }
        _state.value = _state.value.copy(
            isEditingQuickTags = !_state.value.isEditingQuickTags,
            editingTagText = "",
        )
    }

    fun updateEditingTagText(text: String) {
        _state.value = _state.value.copy(editingTagText = text)
    }

    fun addCustomTag() {
        val tag = _state.value.editingTagText.trim()
        if (tag.isBlank()) return
        val user = _state.value.user ?: return
        if (tag in user.customQuickTags) return
        if (user.customQuickTags.size >= MAX_CUSTOM_TAGS) return

        val updatedTags = user.customQuickTags + tag
        _state.value = _state.value.copy(
            user = user.copy(customQuickTags = updatedTags),
            editingTagText = "",
        )
        saveCustomTags(updatedTags)
    }

    fun removeCustomTag(tag: String) {
        val user = _state.value.user ?: return
        val updatedTags = user.customQuickTags - tag
        _state.value = _state.value.copy(
            user = user.copy(customQuickTags = updatedTags),
        )
        saveCustomTags(updatedTags)
    }

    private fun saveCustomTags(tags: List<String>) {
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(isSavingTags = true)
        screenModelScope.launch {
            try {
                userRepository.updateCustomQuickTags(userId, tags)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    error = e.message ?: "Failed to save tags",
                )
            } finally {
                _state.value = _state.value.copy(isSavingTags = false)
            }
        }
    }

    // Phone number
    fun toggleEditPhone() {
        _state.value = _state.value.copy(
            isEditingPhone = !_state.value.isEditingPhone,
            editingPhoneText = _state.value.user?.phoneNumber ?: "",
        )
    }

    fun updateEditingPhoneText(text: String) {
        _state.value = _state.value.copy(editingPhoneText = text)
    }

    fun savePhoneNumber() {
        val userId = authRepository.getCurrentUserId() ?: return
        val phone = _state.value.editingPhoneText.trim().ifBlank { null }

        _state.value = _state.value.copy(isSavingPhone = true)
        screenModelScope.launch {
            try {
                userRepository.updatePhoneNumber(userId, phone)
                _state.value = _state.value.copy(
                    user = _state.value.user?.copy(phoneNumber = phone),
                    isSavingPhone = false,
                    isEditingPhone = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSavingPhone = false,
                    error = e.message ?: "Failed to save phone number",
                )
            }
        }
    }

    // SOS default message
    fun toggleEditSosMessage() {
        _state.value = _state.value.copy(
            isEditingSosMessage = !_state.value.isEditingSosMessage,
            editingSosMessageText = _state.value.user?.sosDefaultMessage ?: "",
        )
    }

    fun updateEditingSosMessageText(text: String) {
        _state.value = _state.value.copy(editingSosMessageText = text)
    }

    fun saveSosMessage() {
        val userId = authRepository.getCurrentUserId() ?: return
        val message = _state.value.editingSosMessageText.trim().ifBlank { null }

        _state.value = _state.value.copy(isSavingSosMessage = true)
        screenModelScope.launch {
            try {
                userRepository.updateSosDefaultMessage(userId, message)
                _state.value = _state.value.copy(
                    user = _state.value.user?.copy(sosDefaultMessage = message),
                    isSavingSosMessage = false,
                    isEditingSosMessage = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSavingSosMessage = false,
                    error = e.message ?: "Failed to save SOS message",
                )
            }
        }
    }

    fun uploadAvatar(imageBytes: ByteArray) {
        val userId = authRepository.getCurrentUserId() ?: return
        _state.value = _state.value.copy(isUploadingAvatar = true, error = null)
        screenModelScope.launch {
            try {
                val url = userRepository.uploadAvatar(userId, imageBytes)
                _state.value = _state.value.copy(
                    user = _state.value.user?.copy(avatarUrl = url),
                    isUploadingAvatar = false,
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isUploadingAvatar = false,
                    error = e.message ?: "Failed to upload avatar",
                )
            }
        }
    }

    fun toggleSosOnly() {
        val userId = authRepository.getCurrentUserId() ?: return
        val user = _state.value.user ?: return
        val newValue = !user.sosOnly

        _state.value = _state.value.copy(
            user = user.copy(sosOnly = newValue),
        )

        screenModelScope.launch {
            try {
                userRepository.updateSosOnly(userId, newValue)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    user = _state.value.user?.copy(sosOnly = !newValue),
                    error = e.message ?: "Failed to update preference",
                )
            }
        }
    }

    fun toggleDayAvailability(dayOfWeek: Int) {
        val userId = authRepository.getCurrentUserId() ?: return
        val current = _state.value.availabilitySchedule
        val existing = current.find { it.dayOfWeek == dayOfWeek }

        val updated = if (existing != null) {
            current.filter { it.dayOfWeek != dayOfWeek }
        } else {
            current + AvailabilitySchedule(
                userId = userId,
                dayOfWeek = dayOfWeek,
                startTime = "00:00:00",
                endTime = "23:59:59",
            )
        }

        _state.value = _state.value.copy(availabilitySchedule = updated)

        screenModelScope.launch {
            try {
                userRepository.setAvailabilitySchedule(userId, updated)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    availabilitySchedule = current,
                    error = e.message ?: "Failed to update availability",
                )
            }
        }
    }

    fun signOut() {
        _state.value = _state.value.copy(isSigningOut = true)
        screenModelScope.launch {
            try {
                authRepository.signOut()
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isSigningOut = false,
                    error = e.message ?: "Failed to sign out",
                )
            }
        }
    }
}
