package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val fullName: String = "Anika Rahman",
    val bloodGroup: String = "A+",
    val gender: String = "Female",
    val phone: String = "+8801712345678",
    val division: String = "Dhaka",
    val district: String = "Dhaka",
    val lastDonationDate: String = "2026-02-15",
    val weight: Float = 58.0f,
    val age: Int = 24,
    val points: Int = 150,
    val verified: Boolean = true
)

@Entity(tableName = "donors")
data class DonorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val bloodGroup: String,
    val gender: String,
    val phone: String,
    val division: String,
    val district: String,
    val area: String,
    val lastDonationDate: String,
    val isAvailable: Boolean = true,
    val rating: Float = 4.8f
)

@Entity(tableName = "blood_requests")
data class BloodRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val hospitalName: String,
    val bloodGroup: String,
    val division: String,
    val district: String,
    val urgency: String, // "Critical", "Urgent", "Normal"
    val unitsNeeded: Int,
    val date: String,
    val time: String,
    val contact: String,
    val status: String = "Open", // "Open", "Accepted", "Completed"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "donation_history")
data class DonationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String,
    val location: String,
    val recipient: String,
    val pointsEarned: Int = 100
)
