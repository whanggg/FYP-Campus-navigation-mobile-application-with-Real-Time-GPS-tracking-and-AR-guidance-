package com.example.fypintiuniversitynavigationwithar.ar

import android.util.Log
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object GoogleDirectionsHelper {
    private const val API_KEY = "AIzaSyCARRtWgwLuMBhMPFGSs_gRR5Q7hrJ3IaI"

    /**
     * Downloads route points from Google Directions API
     */
    suspend fun getRoutePoints(origin: LatLng, dest: LatLng): List<LatLng>? =
        withContext(Dispatchers.IO) {

            try {
                val originParam = "${origin.latitude},${origin.longitude}"
                val destParam = "${dest.latitude},${dest.longitude}"

                val urlStr = ("https://maps.googleapis.com/maps/api/directions/json" +
                        "?origin=${URLEncoder.encode(originParam, "UTF-8")}" +
                        "&destination=${URLEncoder.encode(destParam, "UTF-8")}" +
                        "&mode=walking" +
                        "&key=$API_KEY")

                Log.d("ROUTE_API", "Request: $urlStr")

                val url = URL(urlStr)
                val conn = url.openConnection() as HttpURLConnection

                conn.requestMethod = "GET"
                conn.connectTimeout = 7000
                conn.readTimeout = 7000

                val responseCode = conn.responseCode
                if (responseCode != 200) {
                    val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() }
                    Log.e("ROUTE_API", "HTTP ERROR $responseCode | $errorBody")
                    return@withContext null

                }

                val stream = conn.inputStream.bufferedReader().use { it.readText() }
                Log.d("ROUTE_API_RESPONSE", "Raw JSON: $stream")

                val json = JSONObject(stream)


                val status = json.optString("status", "")
                if (status != "OK") {
                    Log.e("ROUTE_API", "API status=$status | full response = $json")
                    return@withContext null
                }


                val routes = json.getJSONArray("routes")
                if (routes.length() == 0) return@withContext null

                val overview = routes.getJSONObject(0)
                    .getJSONObject("overview_polyline")
                    .getString("points")

                return@withContext decodePolyline(overview)
            } catch (e: Exception) {
                Log.e("ROUTE_API", "Exception: ${e.message}")
                return@withContext null
            }
        }

    /**
     * Decode Google polyline string → list of LatLng
     */
    private fun decodePolyline(encoded: String): List<LatLng> {
        val poly = ArrayList<LatLng>()
        var index = 0
        val len = encoded.length
        var lat = 0
        var lng = 0

        while (index < len) {
            var b: Int
            var shift = 0
            var result = 0

            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1F shl shift)
                shift += 5
            } while (b >= 0x20)

            val dlat = if (result and 1 != 0) (result shr 1).inv() else (result shr 1)
            lat += dlat

            shift = 0
            result = 0

            do {
                b = encoded[index++].code - 63
                result = result or (b and 0x1F shl shift)
                shift += 5
            } while (b >= 0x20)

            val dlng = if (result and 1 != 0) (result shr 1).inv() else (result shr 1)
            lng += dlng

            val latD = lat.toDouble() / 1E5
            val lngD = lng.toDouble() / 1E5

            poly.add(LatLng(latD, lngD))
        }

        return poly
    }
}
