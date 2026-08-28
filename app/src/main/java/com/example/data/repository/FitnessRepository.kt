package com.example.data.repository

import com.example.data.database.ActivityDao
import com.example.data.database.UserDao
import com.example.data.model.ActivityEntity
import com.example.data.model.UserEntity
import com.example.domain.PlanType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlin.math.sqrt

class FitnessRepository(
    private val userDao: UserDao,
    private val activityDao: ActivityDao
) {
    val userProfile: Flow<UserEntity?> = userDao.getUser()
    val allActivities: Flow<List<ActivityEntity>> = activityDao.getAllActivities()
    val activitiesCount: Flow<Int> = activityDao.getActivitiesCount()

    suspend fun getOrCreateUser(): UserEntity {
        val existing = userProfile.firstOrNull() ?: userDao.getUser().firstOrNull()
        if (existing != null) return existing

        val defaultUser = UserEntity(
            displayName = "Atleta TrackFit",
            email = "atleta@trackfit.pro",
            planType = PlanType.FREE.name,
            bio = "Focado em superar limites todos os dias! 🏃‍♂️🚴‍♂️",
            xp = 350, // Starts at Level 2
            level = 2,
            totalDistanceKm = 32.4,
            totalTimeSec = 7400,
            totalElevationM = 450.0
        )
        userDao.insertUser(defaultUser)
        seedDefaultActivities()
        return defaultUser
    }

    suspend fun updateUser(user: UserEntity) {
        userDao.updateUser(user)
    }

    suspend fun updatePlan(planType: PlanType) {
        val user = getOrCreateUser()
        userDao.insertUser(user.copy(planType = planType.name))
    }

    suspend fun addActivity(
        type: String,
        title: String,
        durationMs: Long,
        distanceMeters: Double,
        elevationGainMeters: Double,
        routePointsJson: String,
        avgHeartRate: Int = 140,
        cadenceAvg: Int = 160
    ): Long {
        val distanceKm = distanceMeters / 1000.0
        val durationSec = durationMs / 1000
        val avgSpeedKmh = if (durationSec > 0) (distanceKm / (durationSec / 3600.0)) else 0.0
        
        // Intensity bonus
        val intensityBonus = if (avgHeartRate > 150) 40 else 20
        // XP calculation
        val gainedXp = (distanceKm * 10).toInt() + (elevationGainMeters * 0.5).toInt() + intensityBonus

        val activity = ActivityEntity(
            type = type,
            title = title,
            durationMs = durationMs,
            distanceMeters = distanceMeters,
            avgSpeedKmh = avgSpeedKmh,
            maxSpeedKmh = avgSpeedKmh * 1.3,
            elevationGainMeters = elevationGainMeters,
            routePointsJson = routePointsJson,
            calories = (distanceKm * 65).toInt(),
            avgHeartRate = avgHeartRate,
            cadenceAvg = cadenceAvg,
            timestamp = System.currentTimeMillis()
        )

        val id = activityDao.insertActivity(activity)

        // Update User Profile Stats
        val user = getOrCreateUser()
        val newXp = user.xp + gainedXp
        val newLevel = (sqrt(newXp.toDouble() / 100.0).toInt() + 1).coerceIn(1, 50)
        
        userDao.insertUser(
            user.copy(
                xp = newXp,
                level = newLevel,
                totalDistanceKm = user.totalDistanceKm + distanceKm,
                totalTimeSec = user.totalTimeSec + durationSec,
                totalElevationM = user.totalElevationM + elevationGainMeters
            )
        )

        return id
    }

    suspend fun deleteActivity(id: Long) {
        activityDao.deleteActivityById(id)
    }

    suspend fun resetData() {
        activityDao.clearAll()
        val user = getOrCreateUser()
        userDao.insertUser(
            user.copy(
                xp = 0,
                level = 1,
                totalDistanceKm = 0.0,
                totalTimeSec = 0,
                totalElevationM = 0.0
            )
        )
    }

    private suspend fun seedDefaultActivities() {
        // Seeding standard activities
        // Route points represented by "lat,lng,speed;lat,lng,speed;..."
        // RUN activity
        activityDao.insertActivity(
            ActivityEntity(
                type = "RUN",
                title = "Corrida Matinal no Parque",
                durationMs = 2700000, // 45 mins
                distanceMeters = 8200.0,
                avgSpeedKmh = 10.93,
                maxSpeedKmh = 14.2,
                elevationGainMeters = 45.0,
                routePointsJson = "0,0;0.001,0.001;0.002,0.003;0.001,0.004;0,0.002",
                calories = 530,
                avgHeartRate = 145,
                cadenceAvg = 172,
                timestamp = System.currentTimeMillis() - 86400000 // 1 day ago
            )
        )

        // BIKE activity
        activityDao.insertActivity(
            ActivityEntity(
                type = "BIKE",
                title = "Giro de Estrada Rápido",
                durationMs = 4500000, // 1h 15m
                distanceMeters = 24200.0,
                avgSpeedKmh = 24.2,
                maxSpeedKmh = 38.5,
                elevationGainMeters = 320.0,
                routePointsJson = "0,0;0.003,0.005;0.008,0.012;0.005,0.015;0.002,0.008",
                calories = 850,
                avgHeartRate = 152,
                cadenceAvg = 88,
                timestamp = System.currentTimeMillis() - 172800000 // 2 days ago
            )
        )

        // TRAIL activity
        activityDao.insertActivity(
            ActivityEntity(
                type = "TRAIL",
                title = "Subida Técnica Serra Verde",
                durationMs = 5400000, // 1h 30m
                distanceMeters = 10500.0,
                avgSpeedKmh = 7.0,
                maxSpeedKmh = 12.0,
                elevationGainMeters = 540.0,
                routePointsJson = "0,0;0.002,0.004;0.005,0.010;0.008,0.014;0.004,0.006",
                calories = 980,
                avgHeartRate = 165,
                cadenceAvg = 155,
                timestamp = System.currentTimeMillis() - 345600000 // 4 days ago
            )
        )
    }

    fun getLevelTitle(level: Int): String {
        return when (level) {
            in 1..9 -> "Novato 🔰"
            in 10..24 -> "Corredor 🏃"
            in 25..39 -> "Atleta ⚡"
            in 40..49 -> "Elite 🏆"
            else -> "Lenda 🔥"
        }
    }
}
