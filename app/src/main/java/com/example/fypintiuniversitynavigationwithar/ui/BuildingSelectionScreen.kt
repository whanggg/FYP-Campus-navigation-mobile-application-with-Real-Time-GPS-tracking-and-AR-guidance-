package com.example.fypintiuniversitynavigationwithar.ui

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypintiuniversitynavigationwithar.ar.ARActivity
import com.example.fypintiuniversitynavigationwithar.data.Building
import com.example.fypintiuniversitynavigationwithar.viewmodel.BuildingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildingSelectionScreen(
    viewModel: BuildingViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val buildings by viewModel.buildingList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var selectedBuilding by remember { mutableStateOf<Building?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Select Destination") })
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            // ----------------- LOADING -----------------
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                return@Column
            }

            // ----------------- EMPTY -----------------
            if (buildings.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No buildings available")
                }
                return@Column
            }

            // ----------------- DROPDOWN -----------------
            BuildingDropdown(
                buildings = buildings,
                onSelect = { building ->
                    selectedBuilding = building
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            val canNavigate =
                selectedBuilding != null

            // ----------------- START AR BUTTON -----------------
            Button(
                onClick = {
                    val b = selectedBuilding ?: return@Button
                    val intent = Intent(context, ARActivity::class.java).apply {
                        putExtra("dest_lat", b.latitude!!)
                        putExtra("dest_lng", b.longitude!!)
                        putExtra("building_name", b.name)
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canNavigate
            ) {
                Text("Start AR Navigation")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ----------------- BACK BUTTON -----------------
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Back")
            }
        }
    }
}
