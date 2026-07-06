package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DonationHistoryEntity
import com.example.data.model.ProfileEntity
import com.example.ui.BloodViewModel
import com.example.ui.theme.BloodRed
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.RubyCoral
import com.example.ui.theme.StarGold
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: BloodViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()
    val history by viewModel.donationHistory.collectAsState()

    var isEditing by remember { mutableStateOf(false) }

    // Edit form inputs
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editAge by remember { mutableStateOf("") }
    var editWeight by remember { mutableStateOf("") }
    var editBloodGroup by remember { mutableStateOf("") }
    var editDivision by remember { mutableStateOf("") }
    var editDistrict by remember { mutableStateOf("") }

    var showGroupDropdown by remember { mutableStateOf(false) }
    var showDivisionDropdown by remember { mutableStateOf(false) }

    val bloodGroups = listOf("A+", "B+", "O+", "AB+", "A-", "B-", "O-", "AB-")
    val divisions = listOf("Dhaka", "Chittagong", "Sylhet", "Rajshahi", "Khulna", "Barisal", "Rangpur", "Mymensingh")

    // Bind current profile values to editor when editing is toggled
    LaunchedEffect(isEditing) {
        if (isEditing && profile != null) {
            editName = profile!!.fullName
            editPhone = profile!!.phone
            editAge = profile!!.age.toString()
            editWeight = profile!!.weight.toString()
            editBloodGroup = profile!!.bloodGroup
            editDivision = profile!!.division
            editDistrict = profile!!.district
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // --- 1. Screen Title ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Donor Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                IconButton(
                    onClick = { isEditing = !isEditing },
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = if (isEditing) BloodRed.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Default.Close else Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        tint = if (isEditing) BloodRed else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // --- 2. Edit Profile View ---
        if (isEditing) {
            item {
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
                        Text(
                            text = "Modify Profile Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = editAge,
                                onValueChange = { editAge = it },
                                label = { Text("Age") },
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = editWeight,
                                onValueChange = { editWeight = it },
                                label = { Text("Weight (kg)") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Blood Group drop
                            ExposedDropdownMenuBox(
                                expanded = showGroupDropdown,
                                onExpandedChange = { showGroupDropdown = !showGroupDropdown },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = editBloodGroup,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Blood Group") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showGroupDropdown) },
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = showGroupDropdown,
                                    onDismissRequest = { showGroupDropdown = false }
                                ) {
                                    bloodGroups.forEach { group ->
                                        DropdownMenuItem(
                                            text = { Text(group) },
                                            onClick = {
                                                editBloodGroup = group
                                                showGroupDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Phone
                            OutlinedTextField(
                                value = editPhone,
                                onValueChange = { editPhone = it },
                                label = { Text("Phone") },
                                modifier = Modifier.weight(1.5f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Division drop
                            ExposedDropdownMenuBox(
                                expanded = showDivisionDropdown,
                                onExpandedChange = { showDivisionDropdown = !showDivisionDropdown },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = editDivision,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Division") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showDivisionDropdown) },
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = showDivisionDropdown,
                                    onDismissRequest = { showDivisionDropdown = false }
                                ) {
                                    divisions.forEach { div ->
                                        DropdownMenuItem(
                                            text = { Text(div) },
                                            onClick = {
                                                editDivision = div
                                                showDivisionDropdown = false
                                            }
                                        )
                                    }
                                }
                            }

                            // District
                            OutlinedTextField(
                                value = editDistrict,
                                onValueChange = { editDistrict = it },
                                label = { Text("District") },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val ageVal = editAge.toIntOrNull() ?: 24
                                val weightVal = editWeight.toFloatOrNull() ?: 60.0f
                                if (editName.trim().isEmpty() || editPhone.trim().isEmpty() || editDistrict.trim().isEmpty()) {
                                    Toast.makeText(context, "Fields cannot be empty!", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.updateProfile(
                                        fullName = editName,
                                        bloodGroup = editBloodGroup,
                                        phone = editPhone,
                                        division = editDivision,
                                        district = editDistrict,
                                        age = ageVal,
                                        weight = weightVal
                                    )
                                    Toast.makeText(context, "Profile updated securely!", Toast.LENGTH_SHORT).show()
                                    isEditing = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BloodRed),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Save Changes")
                        }
                    }
                }
            }
        } else {
            // --- 3. Digital Donor Card View ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DeepCrimson, BloodRed, RubyCoral),
                                start = Offset(0f, 0f),
                                end = Offset(1000f, 1000f)
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "DIGITAL DONOR CARD",
                                        color = Color.White.copy(alpha = 0.8f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )
                                }
                                Text(
                                    text = profile?.fullName ?: "Anika Rahman",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Phone: ${profile?.phone ?: "+8801712345678"}",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp
                                )
                            }

                            // Dynamic QR code visual overlay
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(52.dp)) {
                                    val count = 5
                                    val sizeX = size.width / count
                                    val sizeY = size.height / count
                                    // Simulated high tech QR blocks
                                    val pattern = listOf(
                                        listOf(1, 1, 0, 1, 1),
                                        listOf(1, 0, 1, 0, 0),
                                        listOf(0, 1, 1, 1, 1),
                                        listOf(1, 0, 0, 0, 1),
                                        listOf(1, 1, 0, 1, 1)
                                    )
                                    for (r in 0 until count) {
                                        for (c in 0 until count) {
                                            if (pattern[r][c] == 1) {
                                                drawRect(
                                                    color = DeepCrimson,
                                                    topLeft = Offset(c * sizeX, r * sizeY),
                                                    size = Size(sizeX - 1.dp.toPx(), sizeY - 1.dp.toPx())
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            CardDetail(label = "BLOOD TYPE", value = profile?.bloodGroup ?: "A+")
                            CardDetail(label = "AGE", value = "${profile?.age ?: 24} Yrs")
                            CardDetail(label = "WEIGHT", value = "${profile?.weight ?: 58.0f} kg")
                            CardDetail(label = "DISTRICT", value = profile?.district ?: "Dhaka")
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.15f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = StarGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "VERIFIED HERO",
                                    color = StarGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }

                            Text(
                                text = "BloodBD ID: #983-482",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // --- 4. Eligibility Calculator Block ---
        item {
            val lastDonation = profile?.lastDonationDate ?: "2026-02-15"
            val eligibility = calculateEligibility(lastDonation)

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (eligibility.isEligible) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (eligibility.isEligible) SuccessGreen else Color(0xFFFF9800)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (eligibility.isEligible) Icons.Default.CheckCircle else Icons.Default.Info,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = if (eligibility.isEligible) "You Are Eligible To Donate!" else "Rest Period Active",
                            fontWeight = FontWeight.Bold,
                            color = if (eligibility.isEligible) Color(0xFF2E7D32) else Color(0xFFE65100),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = eligibility.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Black.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // --- 5. Donation History Headers ---
        item {
            Text(
                text = "Your Donation History (${history.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // --- 6. Donation History Feed ---
        if (history.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No history logged yet. Tap 'Accept & Donate' on requests to log history!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(history) { log ->
                HistoryRow(log = log)
            }
        }
    }
}

@Composable
fun CardDetail(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.5.sp
        )
        Text(
            text = value,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HistoryRow(log: DonationHistoryEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SuccessGreen.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = SuccessGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Recipient: ${log.recipient}",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "${log.location} • ${log.date}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(StarGold.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "+${log.pointsEarned} XP",
                    color = Color(0xFFC59B00),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class EligibilityInfo(val isEligible: Boolean, val message: String)

fun calculateEligibility(lastDonationDate: String): EligibilityInfo {
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val donationDate = sdf.parse(lastDonationDate) ?: return EligibilityInfo(true, "Ready to save lives!")
        val today = Date()

        val diffInMillis = today.time - donationDate.time
        val diffInDays = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS)

        val daysRequired = 90
        if (diffInDays >= daysRequired) {
            EligibilityInfo(true, "It has been $diffInDays days since your last donation. You are fully ready!")
        } else {
            val daysRemaining = daysRequired - diffInDays
            EligibilityInfo(false, "Rest period: $daysRemaining days remaining before your next eligible donation.")
        }
    } catch (e: Exception) {
        EligibilityInfo(true, "Eligible to donate.")
    }
}
