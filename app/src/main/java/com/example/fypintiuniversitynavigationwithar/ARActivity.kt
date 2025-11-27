package com.example.fypintiuniversitynavigationwithar.ar

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.example.fypintiuniversitynavigationwithar.R
import com.google.android.gms.location.*
import com.google.android.gms.maps.model.LatLng
import io.github.sceneview.ar.ArSceneView
import io.github.sceneview.ar.node.ArModelNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation

class ARActivity : ComponentActivity() {

    // ---------------- AR VARIABLES ----------------
    private lateinit var arSceneView: ArSceneView
    private var pointerNode: ArModelNode? = null

    // ---------------- LOCATION VARIABLES ----------------
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLocation: Location? = null
    private var locationCallback: LocationCallback? = null

    // ---------------- DESTINATION ----------------
    private var destination: LatLng? = null
    private var destinationName: String? = null

    // ---------------- UI ----------------
    private lateinit var tvDistance: TextView
    private lateinit var arrivedOverlay: LinearLayout
    private lateinit var arrivedText: TextView
    private lateinit var btnFinish: Button

    private val MIN_ARRIVAL_DISTANCE = 5f   // 5 meters

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ar)

        Log.d("AR", "ARActivity started")

        // ---------------- READ INTENT ----------------
        val destLat = intent.getDoubleExtra("dest_lat", Double.NaN)
        val destLng = intent.getDoubleExtra("dest_lng", Double.NaN)
        destinationName = intent.getStringExtra("building_name")

        if (destLat.isNaN() || destLng.isNaN()) {
            Toast.makeText(this, "No destination provided", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        destination = LatLng(destLat, destLng)
        Log.d("AR", "Destination: $destinationName ($destLat, $destLng)")

        // ---------------- BIND UI ----------------
        tvDistance = findViewById(R.id.tvDistance)
        arrivedOverlay = findViewById(R.id.arrivedOverlay)
        arrivedText = findViewById(R.id.arrivedText)
        btnFinish = findViewById(R.id.btnFinish)

        btnFinish.setOnClickListener { finish() }

        // ---------------- AR SETUP ----------------
        arSceneView = findViewById(R.id.ar_scene_view)
        lifecycle.addObserver(arSceneView)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        ensureCameraPermission()

        // Load 3D pointer model
        arSceneView.post { loadPointerModel() }
    }

    override fun onResume() {
        super.onResume()
        maybeStartLocationUpdates()
    }

    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
    }

    // ---------------- POINTER MODEL ----------------

    private fun loadPointerModel() {
        if (pointerNode != null) return

        pointerNode = ArModelNode(arSceneView.engine).apply {
            loadModelGlbAsync(
                glbFileLocation = "models/nav_pointer.glb",
                scaleToUnits = 0.35f
            )

            rotation = Rotation(0f, 0f, 0f)
            position = Position(0f, -0.2f, -1.5f)
        }

        arSceneView.addChild(pointerNode!!)
        Log.d("AR", "Pointer model loaded")
    }

    // ---------------- PERMISSIONS ----------------

    private fun ensureCameraPermission() {
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (granted != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                maybeStartLocationUpdates()
            }
        }

    private fun maybeStartLocationUpdates() {
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        )

        if (granted != PackageManager.PERMISSION_GRANTED) {
            requestLocationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else {
            startLocationUpdates()
        }
    }

    private val requestLocationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                startLocationUpdates()
            }
        }

    private fun startLocationUpdates() {
        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000L
        ).setMinUpdateIntervalMillis(1000L).build()

        if (locationCallback == null) {
            locationCallback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    currentLocation = result.lastLocation
                    updateArNavigation()
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            request, locationCallback!!, Looper.getMainLooper()
        )
    }

    private fun stopLocationUpdates() {
        locationCallback?.let { fusedLocationClient.removeLocationUpdates(it) }
    }

    // ---------------- AR NAVIGATION ----------------

    private fun updateArNavigation() {
        val user = currentLocation ?: return
        val dest = destination ?: return

        val distance = user.distanceTo(toLocation(dest))

        // Update distance text
        tvDistance.text = "Distance: ${distance.toInt()} m"

        // Arrival detected
        if (distance < MIN_ARRIVAL_DISTANCE) {
            showArrivalScreen()
            return
        }

        // Bearing to destination
        val bearingToDest = user.bearingTo(toLocation(dest))
        val userHeading = user.bearing
        val relativeAngle = normalizeAngle(bearingToDest - userHeading)

        // Smoothly rotate the pointer to prevent erratic movements
        pointerNode?.rotation = Rotation(0f, -relativeAngle, 0f)

        Log.d("AR", "Distance=$distance | bearing=$bearingToDest | relative=$relativeAngle")
    }

    private fun showArrivalScreen() {
        arrivedOverlay.visibility = android.view.View.VISIBLE
        arrivedText.text = "You have arrived at:\n$destinationName"
        stopLocationUpdates()
        Log.d("AR", "Arrived at destination")
    }

    private fun normalizeAngle(angle: Float): Float {
        var a = angle
        while (a > 180f) a -= 360f
        while (a < -180f) a += 360f
        return a
    }

    private fun toLocation(latLng: LatLng): Location =
        Location("").apply {
            latitude = latLng.latitude
            longitude = latLng.longitude
        }
}
