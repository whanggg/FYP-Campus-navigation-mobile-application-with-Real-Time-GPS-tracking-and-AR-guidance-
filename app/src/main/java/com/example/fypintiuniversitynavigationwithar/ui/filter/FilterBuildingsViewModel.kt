package com.example.fypintiuniversitynavigationwithar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fypintiuniversitynavigationwithar.data.Building
import com.example.fypintiuniversitynavigationwithar.data.FirestoreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FilterBuildingsViewModel : ViewModel() {

    private val repo = FirestoreRepository()

    private val _buildingList = MutableStateFlow<List<Building>>(emptyList())
    val buildingList: StateFlow<List<Building>> = _buildingList.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadBuildings()
    }

    fun loadBuildings() {
        _isLoading.value = true

        viewModelScope.launch {
            repo.getBuildings { list ->

                if (list.isEmpty()) {
                    _errorMessage.value = "No buildings found in Firestore."
                }

                _buildingList.value = list
                _isLoading.value = false
            }
        }
    }
}
