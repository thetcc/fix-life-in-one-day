package com.lifereset.oneday.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lifereset.oneday.data.model.CalibrationType
import com.lifereset.oneday.data.model.ResetPhase

@Entity(tableName = "reset_sessions")
data class ResetSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val phase: String = ResetPhase.MORNING.name,
    val chronicDissatisfaction: String = "",
    val threeComplaints: String = "",
    val observerConclusion: String = "",
    val unbearableTruth: String = "",
    val antiVisionFiveYears: String = "",
    val antiVisionTenYears: String = "",
    val antiVisionEndOfLife: String = "",
    val oldIdentityAndCost: String = "",
    val embarrassingExcuse: String = "",
    val selfProtectionCost: String = "",
    val visionThreeYears: String = "",
    val identityStatementOne: String = "",
    val identityStatementTwo: String = "",
    val identityStatementThree: String = "",
    val firstSmallAction: String = "",
    val eveningStuckReason: String = "",
    val eveningTrueEnemy: String = "",
    val eveningAntiVisionOneLine: String = "",
    val eveningVisionOneLine: String = "",
    val oneYearLens: String = "",
    val oneMonthLens: String = "",
    val morningPhotoPaths: String = "",
    val startedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)

@Entity(tableName = "life_games")
data class LifeGameEntity(
    @PrimaryKey val id: Long = 1L,
    val antiVision: String = "",
    val vision: String = "",
    val identityDeclarations: String = "",
    val oneYearGoal: String = "",
    val oneMonthProject: String = "",
    val oneMonthProgressPercent: Int = 0,
    val constraintsText: String = "",
    val xp: Int = 0,
    val level: Int = 1,
    val activeSince: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_levers")
data class DailyLeverEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateKey: String,
    val isCompleted: Boolean = false,
    val xpReward: Int = 25,
    val consecutiveSkippedDays: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "constraint_checks")
data class ConstraintCheckEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val constraintText: String,
    val kept: Boolean = true,
    val defenseReflection: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "autopilot_logs")
data class AutopilotLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
    val promptQuestion: String,
    val responseText: String,
    val directionScore: Int = 0, // -1: 滑向厌恶, 0: 停滞/未知, 1: 走向理想
    val isIdentityDefense: Boolean = false,
    val photoPath: String? = null
)

@Entity(tableName = "calibration_logs")
data class CalibrationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String = CalibrationType.DAILY_EVENING.name,
    val dateKey: String,
    val alivenessScore: Int = 5, // 1..10
    val summaryText: String,
    val nextAdjustment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
