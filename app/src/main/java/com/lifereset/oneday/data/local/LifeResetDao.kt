package com.lifereset.oneday.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LifeResetDao {

    // Reset Sessions
    @Query("SELECT * FROM reset_sessions ORDER BY startedAt DESC LIMIT 1")
    fun observeLatestSession(): Flow<ResetSessionEntity?>

    @Query("SELECT * FROM reset_sessions ORDER BY startedAt DESC")
    fun observeAllSessions(): Flow<List<ResetSessionEntity>>

    @Query("SELECT * FROM reset_sessions ORDER BY startedAt DESC LIMIT 1")
    suspend fun getLatestSession(): ResetSessionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: ResetSessionEntity): Long

    @Update
    suspend fun updateSession(session: ResetSessionEntity)

    // Life Game
    @Query("SELECT * FROM life_games WHERE id = 1 LIMIT 1")
    fun observeLifeGame(): Flow<LifeGameEntity?>

    @Query("SELECT * FROM life_games WHERE id = 1 LIMIT 1")
    suspend fun getLifeGame(): LifeGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLifeGame(game: LifeGameEntity)

    // Daily Levers
    @Query("SELECT * FROM daily_levers WHERE dateKey = :dateKey ORDER BY createdAt ASC")
    fun observeLeversForDate(dateKey: String): Flow<List<DailyLeverEntity>>

    @Query("SELECT * FROM daily_levers WHERE dateKey = :dateKey AND isCompleted = 0 ORDER BY createdAt ASC")
    fun observeIncompleteLeversForDate(dateKey: String): Flow<List<DailyLeverEntity>>

    @Query("SELECT * FROM daily_levers WHERE dateKey = :dateKey ORDER BY createdAt ASC")
    suspend fun getLeversForDate(dateKey: String): List<DailyLeverEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLever(lever: DailyLeverEntity): Long

    @Update
    suspend fun updateLever(lever: DailyLeverEntity)

    @Query("DELETE FROM daily_levers WHERE id = :id")
    suspend fun deleteLeverById(id: Long)

    // Constraint Checks
    @Query("SELECT * FROM constraint_checks WHERE dateKey = :dateKey ORDER BY id ASC")
    fun observeConstraintsForDate(dateKey: String): Flow<List<ConstraintCheckEntity>>

    @Query("SELECT * FROM constraint_checks ORDER BY dateKey DESC")
    fun observeAllConstraints(): Flow<List<ConstraintCheckEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConstraintCheck(check: ConstraintCheckEntity)

    @Query("SELECT * FROM constraint_checks WHERE dateKey = :dateKey AND constraintText = :text LIMIT 1")
    suspend fun findConstraintCheck(dateKey: String, text: String): ConstraintCheckEntity?

    // Autopilot Logs
    @Query("SELECT * FROM autopilot_logs ORDER BY timestamp DESC")
    fun observeAllAutopilotLogs(): Flow<List<AutopilotLogEntity>>

    @Query("SELECT * FROM autopilot_logs WHERE dateKey = :dateKey ORDER BY timestamp DESC")
    fun observeAutopilotLogsForDate(dateKey: String): Flow<List<AutopilotLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAutopilotLog(log: AutopilotLogEntity): Long

    // Calibration Logs
    @Query("SELECT * FROM calibration_logs ORDER BY createdAt DESC")
    fun observeAllCalibrations(): Flow<List<CalibrationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalibrationLog(log: CalibrationLogEntity): Long
}
