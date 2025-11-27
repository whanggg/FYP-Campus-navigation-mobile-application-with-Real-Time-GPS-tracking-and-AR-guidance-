package com.example.fypintiuniversitynavigationwithar

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.example.fypintiuniversitynavigationwithar.ui.*
import com.example.fypintiuniversitynavigationwithar.ui.filter.FilterBuildingsScreen
import com.example.fypintiuniversitynavigationwithar.data.Building
import com.example.fypintiuniversitynavigationwithar.ar.ARActivity
import com.example.fypintiuniversitynavigationwithar.ui.theme.FYPINTIUniversityNavigationWithARTheme
import com.example.fypintiuniversitynavigationwithar.viewmodel.BuildingViewModel

sealed class Screen {
    object Login : Screen()
    object Register : Screen()
}

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        auth = FirebaseAuth.getInstance()

        setContent {
            FYPINTIUniversityNavigationWithARTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AuthGate(auth)
                    }
                }
            }
        }
    }
}

@Composable
fun AuthGate(auth: FirebaseAuth) {

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    var isSignedIn by remember { mutableStateOf(auth.currentUser != null) }

    if (!isSignedIn) {
        when (currentScreen) {
            is Screen.Login -> LoginScreen(
                onLogin = { email, password ->
                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { if (it.isSuccessful) isSignedIn = true }
                },
                onNavigateToRegister = { currentScreen = Screen.Register }
            )

            is Screen.Register -> RegisterScreen(
                onRegister = { email, password ->
                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { if (it.isSuccessful) isSignedIn = true }
                },
                onNavigateToLogin = { currentScreen = Screen.Login }
            )
        }
        return
    }

    // ---------- SIGNED IN ----------
    val buildingViewModel: BuildingViewModel = viewModel()
    val ctx = LocalContext.current

    var showLocationMap by remember { mutableStateOf(false) }
    var showLocationDetails by remember { mutableStateOf(false) }
    var showBuildingSelection by remember { mutableStateOf(false) }
    var showFilterScreen by remember { mutableStateOf(false) }

    var selectedBuilding by remember { mutableStateOf<Building?>(null) }
    var selectedBuildingName by remember { mutableStateOf<String?>(null) }

    // ---------- LOCATION DETAILS ----------
    if (showLocationDetails) {

        LaunchedEffect(selectedBuildingName) {
            if (!selectedBuildingName.isNullOrEmpty()) {
                buildingViewModel.getBuildingByName(selectedBuildingName!!) { b -> selectedBuilding = b }
            }
        }

        val b = selectedBuilding

        if (b == null) {
            Box(Modifier.fillMaxSize()) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        } else {

            LocationDetailsScreen(
                buildingName = b.name,
                imageUrl = b.imageUrl,
                floors = b.floors.filter { it.isDigit() }.toIntOrNull() ?: 0,
                operatingHours = b.operatingHours,

                onGetRouteClick = {
                    val intent = Intent(ctx, ARActivity::class.java)
                    intent.putExtra("dest_lat", b.latitude)
                    intent.putExtra("dest_lng", b.longitude)
                    intent.putExtra("building_name", b.name)
                    ctx.startActivity(intent)
                },

                onBackClick = {
                    showLocationDetails = false
                    selectedBuilding = null
                }
            )
        }
        return
    }

    // ---------- FILTER SCREEN ----------
    if (showFilterScreen) {
        FilterBuildingsScreen(
            onSelectBuilding = { b ->
                selectedBuilding = b
                selectedBuildingName = b.name
                showFilterScreen = false
                showLocationDetails = true
            },
            onBack = { showFilterScreen = false }
        )
        return
    }

    // ---------- BUILDING SELECTION ----------
    if (showBuildingSelection) {
        BuildingSelectionScreen(onBack = { showBuildingSelection = false })
        return
    }

    // ---------- CURRENT LOCATION MAP ----------
    if (showLocationMap) {
        CurrentLocationMapScreen(onBack = { showLocationMap = false })
        return
    }

    // ---------- HOME ----------
    HomeScreen(
        viewModel = buildingViewModel,
        onARNavigation = { showBuildingSelection = true },
        onCurrentLocation = { showLocationMap = true },
        onFilterBuildings = { showFilterScreen = true },
        onLocationInfo = { showLocationDetails = true },
        onBuildingSelected = { name ->
            selectedBuildingName = name
            showLocationDetails = true
        },
        onSignOut = {
            auth.signOut()
            isSignedIn = false
            currentScreen = Screen.Login
        }
    )
}
