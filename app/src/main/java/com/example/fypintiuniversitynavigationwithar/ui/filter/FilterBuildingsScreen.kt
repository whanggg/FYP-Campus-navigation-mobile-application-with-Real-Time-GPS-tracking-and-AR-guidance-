package com.example.fypintiuniversitynavigationwithar.ui.filter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fypintiuniversitynavigationwithar.data.Building
import com.example.fypintiuniversitynavigationwithar.viewmodel.FilterBuildingsViewModel

@Composable
fun FilterBuildingsScreen(
    viewModel: FilterBuildingsViewModel = viewModel(),
    onSelectBuilding: (Building) -> Unit,
    onBack: () -> Unit
) {
    val buildings by viewModel.buildingList.collectAsState()
    val loading by viewModel.isLoading.collectAsState()
    val error by viewModel.errorMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A))
            .padding(16.dp)
    ) {

        // Back button at top
        TextButton(onClick = onBack) {
            Text("< Back", color = Color.White)
        }

        Text(
            "Campus Buildings",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(Modifier.height(16.dp))

        when {
            loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFFFA726))
                }
            }

            error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(error ?: "Unknown error", color = Color.Red)
                }
            }

            buildings.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No buildings found.", color = Color.White)
                }
            }

            else -> {
                LazyColumn {
                    items(buildings) { building ->
                        BuildingCard(
                            building = building,
                            onClick = { onSelectBuilding(building) }
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}


@Composable
fun BuildingCard(
    building: Building,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2E1E12)),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {

            AsyncImage(
                model = building.imageUrl,
                contentDescription = building.name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    building.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text("Floors: Level ${building.floors}", color = Color.LightGray)
                Text("Hours: ${building.operatingHours}", color = Color.LightGray)
                Text("Latitude: ${building.latitude ?: "-"}", color = Color.LightGray)
                Text("Longitude: ${building.longitude ?: "-"}", color = Color.LightGray)
            }
        }
    }
}
