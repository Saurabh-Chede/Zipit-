package com.example.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MockShipmentRepository
import com.example.data.ShipmentRepository
import com.example.model.DriverProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class ProfileViewModel(
    private val repository: ShipmentRepository = MockShipmentRepository,
) : ViewModel() {

    val driverProfile: StateFlow<DriverProfile> = repository.driverProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = repository.driverProfile.value,
        )

    fun toggleDutyStatus() {
        repository.toggleDutyStatus()
    }

    fun setAutoAcceptPriority(enabled: Boolean) {
        repository.updatePreferences(autoAcceptPriority = enabled)
    }

    fun setShiftNotifications(enabled: Boolean) {
        repository.updatePreferences(shiftNotifications = enabled)
    }

    fun setHapticScanFeedback(enabled: Boolean) {
        repository.updatePreferences(hapticScanFeedback = enabled)
    }

    fun signOut() {
        repository.signOut()
    }
}
