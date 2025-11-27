package com.example.fypintiuniversitynavigationwithar.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.example.fypintiuniversitynavigationwithar.viewmodel.BuildingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchLocationBar(
    allBuildings: List<String>,
    onBuildingSelected: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(bottom = 8.dp)) {

        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                expanded = true
            },
            label = { Text("Search location") },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            singleLine = true
        )

        DropdownMenu(
            expanded = expanded && allBuildings.any { it.contains(query, ignoreCase = true) },
            onDismissRequest = { expanded = false }
        ) {
            allBuildings
                .filter { it.contains(query, ignoreCase = true) }
                .forEach { building ->
                    DropdownMenuItem(
                        text = { Text(building) },
                        onClick = {
                            query = building
                            expanded = false
                            onBuildingSelected(building)
                        }
                    )
                }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: BuildingViewModel = viewModel(),
    onARNavigation: () -> Unit,
    onCurrentLocation: () -> Unit,
    onFilterBuildings: () -> Unit,
    onLocationInfo: () -> Unit,
    onBuildingSelected: (String) -> Unit = {},
    onSignOut: () -> Unit
) {
    val uid = FirebaseAuth.getInstance().currentUser?.uid
    val dbRef = FirebaseDatabase.getInstance().reference
    
    var userName by remember { mutableStateOf("User") }
    var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
    val buildingNames by viewModel.buildingNames.collectAsState()

    // Load user name only once
    LaunchedEffect(uid) {
        uid?.let {
            dbRef.child("users").child(it).get().addOnSuccessListener { snapshot ->
                val email = snapshot.child("email").getValue(String::class.java)
                userName = email ?: "User"
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Hello, $userName!") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            SearchLocationBar(
                allBuildings = buildingNames,
                onBuildingSelected = { name ->
                    searchQuery = TextFieldValue(name)
                    onBuildingSelected(name)
                }
            )

            Button(
                onClick = onARNavigation,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(text = "AR Navigation")
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeFunctionButton("Current Location", Icons.Default.LocationOn, onCurrentLocation)
                    HomeFunctionButton("Real-Time Updates", Icons.Default.Refresh, onCurrentLocation)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HomeFunctionButton("Filter buildings", Icons.Default.Settings, onFilterBuildings)
                    HomeFunctionButton("Location Info", Icons.Default.Info, onLocationInfo)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(50)
            ) {
                Text("Sign Out")
            }
        }
    }
}

@Composable
fun HomeFunctionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(160.dp)
            .height(100.dp)
            .background(Color.White, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = Color.Black, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, color = Color.Black, fontSize = 14.sp)
        }
    }
}