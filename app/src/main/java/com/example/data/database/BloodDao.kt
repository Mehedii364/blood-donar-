package com.example.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BloodRequestEntity
import com.example.data.model.DonationHistoryEntity
import com.example.data.model.DonorEntity
import com.example.data.model.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BloodDao {

    // --- Profile Queries ---
    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<ProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    // --- Donor Queries ---
    @Query("SELECT * FROM donors ORDER BY fullName ASC")
    fun getAllDonors(): Flow<List<DonorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonors(donors: List<DonorEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonor(donor: DonorEntity)

    @Query("SELECT * FROM donors WHERE bloodGroup = :bloodGroup AND division = :division AND (:district = '' OR district = :district)")
    fun searchDonors(bloodGroup: String, division: String, district: String): Flow<List<DonorEntity>>

    // --- Blood Request Queries ---
    @Query("SELECT * FROM blood_requests ORDER BY createdAt DESC")
    fun getAllRequests(): Flow<List<BloodRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: BloodRequestEntity)

    @Query("UPDATE blood_requests SET status = :status WHERE id = :id")
    suspend fun updateRequestStatus(id: Int, status: String)

    @Query("DELETE FROM blood_requests WHERE id = :id")
    suspend fun deleteRequestById(id: Int)

    // --- Donation History Queries ---
    @Query("SELECT * FROM donation_history ORDER BY date DESC")
    fun getDonationHistory(): Flow<List<DonationHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonation(history: DonationHistoryEntity)
}
