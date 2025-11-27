package com.example.fypintiuniversitynavigationwithar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypintiuniversitynavigationwithar.data.Building
import com.example.fypintiuniversitynavigationwithar.data.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BuildingViewModel : ViewModel() {

    private val firestoreRepo = FirestoreRepository()

    private val _buildingList = MutableStateFlow<List<Building>>(emptyList())
    val buildingList: StateFlow<List<Building>> = _buildingList.asStateFlow()

    private val _buildingNames = MutableStateFlow<List<String>>(emptyList())
    val buildingNames: StateFlow<List<String>> = _buildingNames.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadBuildings()
    }

    /**
     * Load all buildings from Firestore.
     */
    fun loadBuildings() {
        viewModelScope.launch {
            _isLoading.value = true

            firestoreRepo.getBuildings { buildings ->
                if (buildings.isNotEmpty()) {
                    _buildingList.value = buildings
                    _buildingNames.value = buildings.map { it.name }
                    _errorMessage.value = null
                } else {
                    _errorMessage.value = "No buildings found."
                }

                _isLoading.value = false
            }
        }
    }

    /**
     * Fetch a single building by name (Firestore only).
     */
    fun getBuildingByName(name: String, onResult: (Building?) -> Unit) {
        viewModelScope.launch {
            firestoreRepo.getBuildingByName(name) { building ->
                onResult(building)
            }
        }
    }
}
