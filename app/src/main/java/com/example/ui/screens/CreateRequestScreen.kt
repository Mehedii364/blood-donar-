package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.BloodViewModel
import com.example.ui.Screen
import com.example.ui.theme.BloodRed
import com.example.ui.theme.DeepCrimson
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRequestScreen(
    viewModel: BloodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var patientName by remember { mutableStateOf("") }
    var hospitalName by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("B+") }
    var division by remember { mutableStateOf("Dhaka") }
    var district by remember { mutableStateOf("") }
    var urgency by remember { mutableStateOf("Urgent") }
    var unitsNeeded by remember { mutableStateOf("1") }
    var contactNo by remember { mutableStateOf("+88017") }
    var dateRequired by remember { mutableStateOf("2026-07-06") }
    var timeRequired by remember { mutableStateOf("12:00 PM") }

    var showGroupDropdown by remember { mutableStateOf(false) }
    var showDivisionDropdown by remember { mutableStateOf(false) }

    val bloodGroups = listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")
    val divisions = listOf("Dhaka", "Chittagong", "Sylhet", "Rajshahi", "Khulna", "Barisal", "Rangpur", "Mymensingh")
    val urgencies = listOf("Normal", "Urgent", "Critical")

    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            dateRequired = "$year-${String.format("%02d", month + 1)}-${String.format("%02d", dayOfMonth)}"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            val amPm = if (hourOfDay < 12) "AM" else "PM"
            val hour = if (hourOfDay % 12 == 0) 12 else hourOfDay % 12
            timeRequired = "${String.format("%02d", hour)}:${String.format("%02d", minute)} $amPm"
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        false
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Title block ---
        Text(
            text = "Request Emergency Blood",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Patient Name
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Hospital Name
                OutlinedTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = { Text("Hospital Name & Branch") },
                    placeholder = { Text("e.g. Savar General Hospital, Dhaka") },
                    leadingIcon = { Icon(Icons.Default.LocalHospital, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Row for Blood Group and Units
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Blood Group selection
                    ExposedDropdownMenuBox(
                        expanded = showGroupDropdown,
                        onExpandedChange = { showGroupDropdown = !showGroupDropdown },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = bloodGroup,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Blood Group") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGroupDropdown) },
                            modifier = Modifier.menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = showGroupDropdown,
                            onDismissRequest = { showGroupDropdown = false }
                        ) {
                            bloodGroups.forEach { group ->
                                DropdownMenuItem(
                                    text = { Text(group) },
                                    onClick = {
                                        bloodGroup = group
                                        showGroupDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // Units needed
                    OutlinedTextField(
                        value = unitsNeeded,
                        onValueChange = { unitsNeeded = it },
                        label = { Text("Units Needed") },
                        leadingIcon = { Icon(Icons.Default.FormatListNumbered, contentDescription = null) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Row for Division and District
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Division selection
                    ExposedDropdownMenuBox(
                        expanded = showDivisionDropdown,
                        onExpandedChange = { showDivisionDropdown = !showDivisionDropdown },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = division,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Division") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDivisionDropdown) },
                            modifier = Modifier.menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = showDivisionDropdown,
                            onDismissRequest = { showDivisionDropdown = false }
                        ) {
                            divisions.forEach { div ->
                                DropdownMenuItem(
                                    text = { Text(div) },
                                    onClick = {
                                        division = div
                                        showDivisionDropdown = false
                                    }
                                )
                            }
                        }
                    }

                    // District
                    OutlinedTextField(
                        value = district,
                        onValueChange = { district = it },
                        label = { Text("District") },
                        placeholder = { Text("e.g. Savar") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Urgency level row
                Column {
                    Text(
                        text = "Urgency Level",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        urgencies.forEach { level ->
                            val color = when (level) {
                                "Critical" -> BloodRed
                                "Urgent" -> Color(0xFFFF9800)
                                else -> Color(0xFF4CAF50)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (urgency == level) color else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable { urgency = level }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = level,
                                    color = if (urgency == level) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                // Contact No
                OutlinedTextField(
                    value = contactNo,
                    onValueChange = { contactNo = it },
                    label = { Text("Contact Number") },
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                // Row for Date and Time Pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = dateRequired,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date Required") },
                        leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                        modifier = Modifier
                            .weight(1f)
                            .clickable { datePickerDialog.show() },
                        enabled = false, // delegate to card container touch
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    OutlinedTextField(
                        value = timeRequired,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Time Required") },
                        leadingIcon = { Icon(Icons.Default.AccessTime, contentDescription = null) },
                        modifier = Modifier
                            .weight(1f)
                            .clickable { timePickerDialog.show() },
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        // Action Trigger Button
        Button(
            onClick = {
                // Form validation checks
                if (patientName.trim().isEmpty() || hospitalName.trim().isEmpty() || district.trim().isEmpty() || contactNo.trim().isEmpty()) {
                    Toast.makeText(context, "Please complete all fields first!", Toast.LENGTH_SHORT).show()
                } else {
                    val units = unitsNeeded.toIntOrNull() ?: 1
                    viewModel.addBloodRequest(
                        patientName = patientName,
                        hospital = hospitalName,
                        bloodGroup = bloodGroup,
                        division = division,
                        district = district,
                        urgency = urgency,
                        units = units,
                        contact = contactNo,
                        date = dateRequired,
                        time = timeRequired
                    )
                    Toast.makeText(context, "Blood request broadcasted successfully!", Toast.LENGTH_LONG).show()
                    viewModel.navigateTo(Screen.Dashboard)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_request_button")
        ) {
            Icon(Icons.Default.Campaign, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Broadcast Request",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
