package com.example.fypintiuniversitynavigationwithar.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.fypintiuniversitynavigationwithar.data.Building

@Composable
fun BuildingDropdown(
    buildings: List<Building>,
    onSelect: (Building) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedName by remember { mutableStateOf("Select destination") }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = { },
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = if (expanded) "Collapse" else "Expand"
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            if (buildings.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No buildings available") },
                    onClick = { expanded = false }
                )
            } else {
                buildings.forEach { building ->
                    DropdownMenuItem(
                        text = { Text(building.name.ifEmpty { "Unnamed Building" }) },
                        onClick = {
                            selectedName = building.name.ifEmpty { "Unnamed Building" }
                            expanded = false
                            onSelect(building)
                        }
                    )
                }
            }
        }
    }
}

