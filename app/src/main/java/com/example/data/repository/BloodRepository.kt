package com.example.data.repository

import com.example.data.database.BloodDao
import com.example.data.model.BloodRequestEntity
import com.example.data.model.DonationHistoryEntity
import com.example.data.model.DonorEntity
import com.example.data.model.ProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow

class BloodRepository(private val bloodDao: BloodDao) {

    val profile: Flow<ProfileEntity?> = bloodDao.getProfile()
    val allDonors: Flow<List<DonorEntity>> = bloodDao.getAllDonors()
    val allRequests: Flow<List<BloodRequestEntity>> = bloodDao.getAllRequests()
    val donationHistory: Flow<List<DonationHistoryEntity>> = bloodDao.getDonationHistory()

    suspend fun updateProfile(profile: ProfileEntity) {
        bloodDao.insertProfile(profile)
    }

    suspend fun addDonor(donor: DonorEntity) {
        bloodDao.insertDonor(donor)
    }

    fun searchDonors(bloodGroup: String, division: String, district: String): Flow<List<DonorEntity>> {
        return bloodDao.searchDonors(bloodGroup, division, district)
    }

    suspend fun addRequest(request: BloodRequestEntity) {
        bloodDao.insertRequest(request)
    }

    suspend fun updateRequestStatus(id: Int, status: String) {
        bloodDao.updateRequestStatus(id, status)
    }

    suspend fun deleteRequest(id: Int) {
        bloodDao.deleteRequestById(id)
    }

    suspend fun addDonation(donation: DonationHistoryEntity) {
        bloodDao.insertDonation(donation)
        // Also update user profile points (add 100 points per donation)
        val currentProfile = bloodDao.getProfile().first() ?: ProfileEntity()
        val updatedProfile = currentProfile.copy(
            points = currentProfile.points + donation.pointsEarned,
            lastDonationDate = donation.date
        )
        bloodDao.insertProfile(updatedProfile)
    }

    // Seed realistic Bangladesh blood donor system data if empty
    suspend fun seedDatabaseIfEmpty() {
        // Seed Profile if none exists
        val currentProfile = bloodDao.getProfile().first()
        if (currentProfile == null) {
            bloodDao.insertProfile(
                ProfileEntity(
                    id = 1,
                    fullName = "Anika Rahman",
                    bloodGroup = "A+",
                    gender = "Female",
                    phone = "+8801712345678",
                    division = "Dhaka",
                    district = "Dhaka",
                    lastDonationDate = "2026-02-15",
                    weight = 58.0f,
                    age = 24,
                    points = 250,
                    verified = true
                )
            )
        }

        // Seed Donors
        val existingDonors = bloodDao.getAllDonors().first()
        if (existingDonors.isEmpty()) {
            val defaultDonors = listOf(
                DonorEntity(
                    fullName = "Anisur Rahman",
                    bloodGroup = "B+",
                    gender = "Male",
                    phone = "+8801711223344",
                    division = "Dhaka",
                    district = "Dhaka",
                    area = "Savar Bus Stand",
                    lastDonationDate = "2026-03-10",
                    isAvailable = true,
                    rating = 4.9f
                ),
                DonorEntity(
                    fullName = "Sultana Kamal",
                    bloodGroup = "O-",
                    gender = "Female",
                    phone = "+8801822334455",
                    division = "Dhaka",
                    district = "Dhaka",
                    area = "Dhanmondi 32",
                    lastDonationDate = "2026-06-25", // Recent donation - not available yet (requires 3 months)
                    isAvailable = false,
                    rating = 4.8f
                ),
                DonorEntity(
                    fullName = "Tasnim Alam",
                    bloodGroup = "AB+",
                    gender = "Male",
                    phone = "+8801933445566",
                    division = "Chittagong",
                    district = "Chittagong",
                    area = "Halishahar",
                    lastDonationDate = "2026-01-12",
                    isAvailable = true,
                    rating = 4.7f
                ),
                DonorEntity(
                    fullName = "Zahid Hasan",
                    bloodGroup = "O+",
                    gender = "Male",
                    phone = "+8801544556677",
                    division = "Sylhet",
                    district = "Sylhet",
                    area = "Zindabazar",
                    lastDonationDate = "2026-02-28",
                    isAvailable = true,
                    rating = 4.9f
                ),
                DonorEntity(
                    fullName = "Fariha Kabir",
                    bloodGroup = "A+",
                    gender = "Female",
                    phone = "+8801655667788",
                    division = "Rajshahi",
                    district = "Rajshahi",
                    area = "Motihar",
                    lastDonationDate = "2025-11-20",
                    isAvailable = true,
                    rating = 4.6f
                ),
                DonorEntity(
                    fullName = "Ariful Islam",
                    bloodGroup = "A-",
                    gender = "Male",
                    phone = "+8801766778899",
                    division = "Khulna",
                    district = "Khulna",
                    area = "Boyra",
                    lastDonationDate = "2025-08-15",
                    isAvailable = true,
                    rating = 4.8f
                ),
                DonorEntity(
                    fullName = "Maksudur Rahman",
                    bloodGroup = "B-",
                    gender = "Male",
                    phone = "+8801877889900",
                    division = "Barisal",
                    district = "Barisal",
                    area = "Sadar Road",
                    lastDonationDate = "2026-04-05",
                    isAvailable = true,
                    rating = 4.5f
                ),
                DonorEntity(
                    fullName = "Nusrat Jahan",
                    bloodGroup = "AB-",
                    gender = "Female",
                    phone = "+8801988990011",
                    division = "Rangpur",
                    district = "Rangpur",
                    area = "Sadar",
                    lastDonationDate = "2025-09-02",
                    isAvailable = true,
                    rating = 4.7f
                ),
                DonorEntity(
                    fullName = "Sajjad Hossain",
                    bloodGroup = "B+",
                    gender = "Male",
                    phone = "+8801711122233",
                    division = "Dhaka",
                    district = "Dhaka",
                    area = "Mirpur 10",
                    lastDonationDate = "2026-01-05",
                    isAvailable = true,
                    rating = 4.9f
                ),
                DonorEntity(
                    fullName = "Rifat Chowdhury",
                    bloodGroup = "O+",
                    gender = "Male",
                    phone = "+8801322233344",
                    division = "Chittagong",
                    district = "Chittagong",
                    area = "GEC Circle",
                    lastDonationDate = "2026-03-22",
                    isAvailable = true,
                    rating = 4.8f
                ),
                DonorEntity(
                    fullName = "Nadia Islam",
                    bloodGroup = "A+",
                    gender = "Female",
                    phone = "+8801433344455",
                    division = "Sylhet",
                    district = "Sylhet",
                    area = "Uposhahar",
                    lastDonationDate = "2026-02-14",
                    isAvailable = true,
                    rating = 4.9f
                )
            )
            bloodDao.insertDonors(defaultDonors)
        }

        // Seed Blood Requests
        val existingRequests = bloodDao.getAllRequests().first()
        if (existingRequests.isEmpty()) {
            val defaultRequests = listOf(
                BloodRequestEntity(
                    patientName = "Mizanur Rahman",
                    hospitalName = "Dhaka Medical College Hospital",
                    bloodGroup = "O-",
                    division = "Dhaka",
                    district = "Dhaka",
                    urgency = "Critical",
                    unitsNeeded = 2,
                    date = "2026-07-06",
                    time = "10:00 AM",
                    contact = "+8801712000111",
                    status = "Open"
                ),
                BloodRequestEntity(
                    patientName = "Sajeda Begum",
                    hospitalName = "Chittagong Medical College Hospital",
                    bloodGroup = "A+",
                    division = "Chittagong",
                    district = "Chittagong",
                    urgency = "Urgent",
                    unitsNeeded = 1,
                    date = "2026-07-07",
                    time = "02:30 PM",
                    contact = "+8801815000222",
                    status = "Open"
                ),
                BloodRequestEntity(
                    patientName = "Karim Uddin",
                    hospitalName = "Sylhet MAG Osmani Medical College",
                    bloodGroup = "B+",
                    division = "Sylhet",
                    district = "Sylhet",
                    urgency = "Normal",
                    unitsNeeded = 1,
                    date = "2026-07-08",
                    time = "11:00 AM",
                    contact = "+8801516000333",
                    status = "Open"
                )
            )
            for (request in defaultRequests) {
                bloodDao.insertRequest(request)
            }
        }

        // Seed Donation History
        val existingHistory = bloodDao.getDonationHistory().first()
        if (existingHistory.isEmpty()) {
            val defaultHistory = listOf(
                DonationHistoryEntity(
                    date = "2026-02-15",
                    location = "Dhaka Central Blood Bank",
                    recipient = "Rahima Khatun",
                    pointsEarned = 100
                ),
                DonationHistoryEntity(
                    date = "2025-10-10",
                    location = "Savar General Hospital",
                    recipient = "Abul Kashem",
                    pointsEarned = 100
                )
            )
            for (history in defaultHistory) {
                bloodDao.insertDonation(history)
            }
        }
    }
}
