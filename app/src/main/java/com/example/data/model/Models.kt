package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserEntity(
    @PrimaryKey val id: String = "current_user",
    val displayName: String,
    val email: String,
    val planType: String, // "FREE", "PRO", "ELITE"
    val bio: String,
    val xp: Int = 0,
    val level: Int = 1,
    val totalDistanceKm: Double = 0.0,
    val totalTimeSec: Long = 0,
    val totalElevationM: Double = 0.0,
    val weeklyGoalKm: Double = 10.0,
    val monthlyGoalKm: Double = 40.0
)

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "RUN", "BIKE", "WALK", "TRAIL", "MTB", "SWIM"
    val title: String,
    val durationMs: Long,
    val distanceMeters: Double,
    val avgSpeedKmh: Double,
    val maxSpeedKmh: Double,
    val elevationGainMeters: Double,
    val routePointsJson: String, // Serialized points for map drawing, e.g. "lat,lng;lat,lng"
    val calories: Int,
    val avgHeartRate: Int,
    val cadenceAvg: Int,
    val timestamp: Long,
    val syncedToCloud: Boolean = false
)
