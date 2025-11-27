package com.example.fypintiuniversitynavigationwithar.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val COLLECTION = "Campus Buildings"

    fun getBuildings(onResult: (List<Building>) -> Unit) {

        db.collection(COLLECTION)
            .get()
            .addOnSuccessListener { result ->

                val buildings = result.documents.mapNotNull { doc ->

                    Log.d("FIRESTORE", "Loaded doc: ${doc.id} => ${doc.data}")

                    val floorsParsed = when (val rawFloors = doc.get("floors")) {
                        is String -> rawFloors
                        is Number -> "Level ${rawFloors.toInt()}"
                        else -> "Level 1"
                    }

                    val lat = (doc.getDouble("latitude") ?: 0.0)
                    val lng = (doc.getDouble("longitude") ?: 0.0)

                    Building(
                        id = doc.id,
                        name = doc.getString("name") ?: doc.id,
                        floors = floorsParsed,
                        operatingHours = doc.getString("operation_hours") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: "",
                        latitude = lat,
                        longitude = lng
                    )
                }

                onResult(buildings)
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE", "Error loading buildings", e)
                onResult(emptyList())
            }
    }

    fun getBuildingByName(name: String, onResult: (Building?) -> Unit) {

        db.collection(COLLECTION)
            .whereEqualTo("name", name)
            .limit(1)
            .get()
            .addOnSuccessListener { result ->

                val doc = result.documents.firstOrNull() ?: return@addOnSuccessListener onResult(null)

                val floorsParsed = when (val rawFloors = doc.get("floors")) {
                    is String -> rawFloors
                    is Number -> "Level ${rawFloors.toInt()}"
                    else -> "Level 1"
                }

                val lat = (doc.getDouble("latitude") ?: 0.0)
                val lng = (doc.getDouble("longitude") ?: 0.0)

                val building = Building(
                    id = doc.id,
                    name = doc.getString("name") ?: doc.id,
                    floors = floorsParsed,
                    operatingHours = doc.getString("operation_hours") ?: "",
                    imageUrl = doc.getString("imageUrl") ?: "",
                    latitude = lat,
                    longitude = lng
                )

                onResult(building)
            }
            .addOnFailureListener {
                Log.e("FIRESTORE", "Error fetching building: ${it.message}")
                onResult(null)
            }
    }
}
