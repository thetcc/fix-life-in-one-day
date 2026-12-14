package com.lifereset.oneday.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lifereset.oneday.LifeResetApp
import com.lifereset.oneday.data.local.AutopilotLogEntity
import com.lifereset.oneday.data.local.CalibrationLogEntity
import com.lifereset.oneday.data.local.ConstraintCheckEntity
import com.lifereset.oneday.data.local.DailyLeverEntity
import com.lifereset.oneday.data.local.LifeGameEntity
import com.lifereset.oneday.data.local.ResetSessionEntity
import com.lifereset.oneday.data.model.CalibrationType
import com.lifereset.oneday.data.model.ResetPhase
import com.lifereset.oneday.notifications.ReminderScheduler
import com.lifereset.oneday.util.DomainRules
import com.lifereset.oneday.widget.LifeResetWidget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class SettingsUiState(
    val autopilotEnabled: Boolean = true,
    val dailyPulseCount: Int = 3,
    val jitterMinutes: Int = 15,
    val eveningHour: Int = 21,
    val eveningMinute: Int = 30,
    val appLockEnabled: Boolean = false,
    val hasAppLockPin: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class LifeResetViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LifeResetApp
    private val dao = app.database.dao()
    private val prefs = app.preferences

    private val _currentDate = MutableStateFlow(LocalDate.now())
    val todayKey: StateFlow<String> = _currentDate
        .map { it.toString() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LocalDate.now().toString())

    private val _hasCompletedOnboarding = MutableStateFlow(prefs.hasCompletedOnboarding)
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding

    private val _recurringLevers = MutableStateFlow(parseRecurringLevers(prefs.recurringLeversText))
    val recurringLevers: StateFlow<List<String>> = _recurringLevers

    val lifeGame: StateFlow<LifeGameEntity?> = dao.observeLifeGame()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val latestSession: StateFlow<ResetSessionEntity?> = dao.observeLatestSession()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allSessions: StateFlow<List<ResetSessionEntity>> = dao.observeAllSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayLevers: StateFlow<List<DailyLeverEntity>> = _currentDate
        .flatMapLatest { date -> dao.observeLeversForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val yesterdayIncompleteLevers: StateFlow<List<DailyLeverEntity>> = _currentDate
        .flatMapLatest { date -> dao.observeIncompleteLeversForDate(date.minusDays(1).toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayConstraints: StateFlow<List<ConstraintCheckEntity>> = _currentDate
        .flatMapLatest { date -> dao.observeConstraintsForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allConstraints: StateFlow<List<ConstraintCheckEntity>> = dao.observeAllConstraints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayAutopilotLogs: StateFlow<List<AutopilotLogEntity>> = _currentDate
        .flatMapLatest { date -> dao.observeAutopilotLogsForDate(date.toString()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val autopilotLogs: StateFlow<List<AutopilotLogEntity>> = dao.observeAllAutopilotLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calibrations: StateFlow<List<CalibrationLogEntity>> = dao.observeAllCalibrations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _settings = MutableStateFlow(
        SettingsUiState(
            autopilotEnabled = prefs.autopilotEnabled,
            dailyPulseCount = prefs.dailyPulseCount,
            jitterMinutes = prefs.jitterMinutes,
            eveningHour = prefs.eveningCalibrationHour,
            eveningMinute = prefs.eveningCalibrationMinute,
            appLockEnabled = prefs.appLockEnabled,
            hasAppLockPin = prefs.appLockPin.isNotBlank()
        )
    )
    val settings: StateFlow<SettingsUiState> = _settings

    val daysSinceReset: StateFlow<Int> = combine(_currentDate, lifeGame) { date, game ->
        if (game == null) {
            0
        } else {
            val resetDay = prefs.lastResetCompletedEpochDay
            if (resetDay > 0L) {
                (date.toEpochDay() - resetDay).toInt().coerceAtLeast(0) + 1
            } else {
                1
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val isDay7AuditDue: StateFlow<Boolean> = combine(_currentDate, lifeGame, calibrations) { date, game, calLogs ->
        if (game == null) {
            false
        } else {
            val hasRecentAudit = calLogs.any {
                it.type == CalibrationType.DAY_7_AUDIT.name && it.dateKey == date.toString()
            }
            DomainRules.isDay7AuditDue(
                currentEpochDay = date.toEpochDay(),
                lastResetCompletedEpochDay = prefs.lastResetCompletedEpochDay,
                hasCompletedAuditToday = hasRecentAudit
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isMonthlyBossAuditDue: StateFlow<Boolean> = combine(_currentDate, lifeGame, calibrations) { date, game, calLogs ->
        if (game == null) {
            false
        } else {
            val isLastDay = date.dayOfMonth == date.lengthOfMonth()
            val hasDoneToday = calLogs.any {
                it.type == CalibrationType.MONTHLY_BOSS.name && it.dateKey == date.toString()
            }
            isLastDay && !hasDoneToday
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        ensureRecurringLeversForDate(_currentDate.value)
    }

    private fun parseRecurringLevers(raw: String): List<String> {
        return DomainRules.parseRecurringLevers(raw)
    }

    fun completeOnboarding() {
        prefs.hasCompletedOnboarding = true
        _hasCompletedOnboarding.value = true
    }

    fun showOnboardingAgain() {
        _hasCompletedOnboarding.value = false
    }

    fun saveRecurringLevers(items: List<String>) {
        val cleaned = items.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(5)
        prefs.recurringLeversText = cleaned.joinToString("\n")
        _recurringLevers.value = cleaned
        // 同步补充到今天尚未存在的固定小事
        viewModelScope.launch {
            val today = _currentDate.value.toString()
            val existingTitles = dao.getLeversForDate(today).map { it.title }.toSet()
            var changed = false
            cleaned.forEach { title ->
                if (title !in existingTitles) {
                    dao.insertLever(DailyLeverEntity(title = title, dateKey = today))
                    changed = true
                }
            }
            if (changed) {
                prefs.lastRecurringSeededDate = today
                LifeResetWidget.requestUpdate(app)
            }
        }
    }

    private fun ensureRecurringLeversForDate(date: LocalDate) {
        viewModelScope.launch {
            val dateStr = date.toString()
            if (prefs.lastRecurringSeededDate == dateStr) return@launch
            val game = dao.getLifeGame() ?: return@launch
            val templates = parseRecurringLevers(prefs.recurringLeversText)
            if (templates.isEmpty()) return@launch
            // 仅在重启日生效后才自动填充（如果用户在昨晚选择“明天开始”，今天会正常命中）
            if (game.activeSince > 0L) {
                val existingTitles = dao.getLeversForDate(dateStr).map { it.title }.toSet()
                var inserted = false
                templates.forEach { title ->
                    if (title !in existingTitles) {
                        dao.insertLever(DailyLeverEntity(title = title, dateKey = dateStr))
                        inserted = true
                    }
                }
                prefs.lastRecurringSeededDate = dateStr
                if (inserted) {
                    LifeResetWidget.requestUpdate(app)
                }
            }
        }
    }

    fun refreshDateIfNeeded() {
        val now = LocalDate.now()
        if (_currentDate.value != now) {
            _currentDate.value = now
            LifeResetWidget.requestUpdate(app)
        }
        ensureRecurringLeversForDate(now)
    }

    fun startNewResetSession() {
        viewModelScope.launch {
            dao.insertSession(ResetSessionEntity(phase = ResetPhase.MORNING.name))
        }
    }

    fun updateResetSession(session: ResetSessionEntity) {
        viewModelScope.launch {
            dao.updateSession(session)
        }
    }

    fun appendMorningHandwritingPhoto(session: ResetSessionEntity, photoPath: String) {
        viewModelScope.launch {
            val current = session.morningPhotoPaths
                .split("|")
                .filter { it.isNotBlank() } + photoPath
            dao.updateSession(session.copy(morningPhotoPaths = current.joinToString("|")))
        }
    }

    fun advanceSessionPhase(session: ResetSessionEntity, nextPhase: ResetPhase) {
        viewModelScope.launch {
            dao.updateSession(
                session.copy(
                    phase = nextPhase.name,
                    completedAt = if (nextPhase == ResetPhase.COMPLETED) System.currentTimeMillis() else null
                )
            )
            if (nextPhase == ResetPhase.DAYTIME) {
                prefs.autopilotEnabled = true
                prefs.dailyPulseCount = 6
                _settings.value = _settings.value.copy(autopilotEnabled = true, dailyPulseCount = 6)
                ReminderScheduler.scheduleDailyReminders(app, prefs)
            }
        }
    }

    fun launchLifeGameFromSession(
        session: ResetSessionEntity,
        constraintsText: String,
        initialLevers: List<String>,
        startTomorrow: Boolean = false
    ) {
        viewModelScope.launch {
            val targetDate = if (startTomorrow) {
                _currentDate.value.plusDays(1)
            } else {
                _currentDate.value
            }
            val targetDateKey = targetDate.toString()
            val declarations = listOf(
                session.identityStatementOne,
                session.identityStatementTwo,
                session.identityStatementThree
            ).filter { it.isNotBlank() }.joinToString("\n")

            val existing = dao.getLifeGame()
            val game = LifeGameEntity(
                id = 1L,
                antiVision = session.eveningAntiVisionOneLine.ifBlank { session.antiVisionFiveYears },
                vision = session.eveningVisionOneLine.ifBlank { session.visionThreeYears },
                identityDeclarations = declarations,
                oneYearGoal = session.oneYearLens,
                oneMonthProject = session.oneMonthLens,
                oneMonthProgressPercent = existing?.oneMonthProgressPercent ?: 0,
                constraintsText = constraintsText,
                xp = (existing?.xp ?: 0) + 50,
                level = ((existing?.xp ?: 0) + 50) / 100 + 1,
                activeSince = existing?.activeSince ?: System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            dao.upsertLifeGame(game)

            val cleanedLevers = initialLevers.map { it.trim() }.filter { it.isNotBlank() }.take(3)
            if (cleanedLevers.isNotEmpty()) {
                // 存入每日固定关键小事模板，次日自动延续
                prefs.recurringLeversText = cleanedLevers.joinToString("\n")
                _recurringLevers.value = cleanedLevers
                val existingOnTarget = dao.getLeversForDate(targetDateKey).map { it.title }.toSet()
                cleanedLevers.forEach { title ->
                    if (title !in existingOnTarget) {
                        dao.insertLever(DailyLeverEntity(title = title, dateKey = targetDateKey))
                    }
                }
                if (!startTomorrow) {
                    prefs.lastRecurringSeededDate = targetDateKey
                }
            }

            dao.updateSession(
                session.copy(
                    phase = ResetPhase.COMPLETED.name,
                    completedAt = System.currentTimeMillis()
                )
            )
            prefs.lastResetCompletedEpochDay = _currentDate.value.toEpochDay()

            // 重启日完成后，自动将 6 次高频提醒降回日常舒适频率（3 次/天）
            if (prefs.dailyPulseCount > 3) {
                prefs.dailyPulseCount = 3
                _settings.value = _settings.value.copy(dailyPulseCount = 3)
                ReminderScheduler.scheduleDailyReminders(app, prefs)
            }

            LifeResetWidget.requestUpdate(app)
        }
    }

    fun updateLifeGame(updated: LifeGameEntity) {
        viewModelScope.launch {
            dao.upsertLifeGame(updated.copy(updatedAt = System.currentTimeMillis()))
            LifeResetWidget.requestUpdate(app)
        }
    }

    fun addDailyLever(
        title: String,
        forTomorrow: Boolean = false,
        saveAsRecurring: Boolean = false
    ) {
        val trimmed = title.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            val targetDate = if (forTomorrow) {
                _currentDate.value.plusDays(1).toString()
            } else {
                _currentDate.value.toString()
            }
            dao.insertLever(DailyLeverEntity(title = trimmed, dateKey = targetDate))
            if (saveAsRecurring) {
                val nextTemplates = (_recurringLevers.value + trimmed).distinct().take(5)
                prefs.recurringLeversText = nextTemplates.joinToString("\n")
                _recurringLevers.value = nextTemplates
            }
            if (!forTomorrow) {
                LifeResetWidget.requestUpdate(app)
            }
        }
    }

    fun carryOverLeverToToday(lever: DailyLeverEntity) {
        viewModelScope.launch {
            val currentTodayKey = _currentDate.value.toString()
            dao.updateLever(
                lever.copy(
                    dateKey = currentTodayKey,
                    consecutiveSkippedDays = lever.consecutiveSkippedDays + 1
                )
            )
            LifeResetWidget.requestUpdate(app)
        }
    }

    fun toggleLever(lever: DailyLeverEntity) {
        viewModelScope.launch {
            val newCompleted = !lever.isCompleted
            dao.updateLever(lever.copy(isCompleted = newCompleted))

            val game = dao.getLifeGame()
            if (game != null) {
                val delta = if (newCompleted) lever.xpReward else -lever.xpReward
                val nextXp = (game.xp + delta).coerceAtLeast(0)
                val nextLevel = nextXp / 100 + 1
                dao.upsertLifeGame(
                    game.copy(xp = nextXp, level = nextLevel, updatedAt = System.currentTimeMillis())
                )
            }
            LifeResetWidget.requestUpdate(app)
        }
    }

    fun completeLeverFromFocus(lever: DailyLeverEntity) {
        if (lever.isCompleted) return
        toggleLever(lever)
    }

    fun deleteLever(id: Long) {
        viewModelScope.launch {
            dao.deleteLeverById(id)
            LifeResetWidget.requestUpdate(app)
        }
    }

    fun recordConstraintStatus(constraintText: String, kept: Boolean, reflection: String = "") {
        viewModelScope.launch {
            val currentTodayKey = _currentDate.value.toString()
            val existing = dao.findConstraintCheck(currentTodayKey, constraintText)
            if (existing != null) {
                dao.upsertConstraintCheck(
                    existing.copy(
                        kept = kept,
                        defenseReflection = reflection.ifBlank { existing.defenseReflection },
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                dao.upsertConstraintCheck(
                    ConstraintCheckEntity(
                        dateKey = currentTodayKey,
                        constraintText = constraintText,
                        kept = kept,
                        defenseReflection = reflection
                    )
                )
            }
        }
    }

    fun addAutopilotLog(
        question: String,
        response: String,
        directionScore: Int,
        isIdentityDefense: Boolean,
        photoPath: String? = null
    ) {
        if (response.isBlank() && photoPath == null) return
        viewModelScope.launch {
            dao.insertAutopilotLog(
                AutopilotLogEntity(
                    dateKey = _currentDate.value.toString(),
                    promptQuestion = question,
                    responseText = response.trim(),
                    directionScore = directionScore,
                    isIdentityDefense = isIdentityDefense,
                    photoPath = photoPath
                )
            )
        }
    }

    fun addCalibrationLog(
        type: CalibrationType,
        alivenessScore: Int,
        summaryText: String,
        nextAdjustment: String,
        tomorrowLevers: List<String> = emptyList()
    ) {
        if (summaryText.isBlank()) return
        viewModelScope.launch {
            val currentTodayKey = _currentDate.value.toString()
            dao.insertCalibrationLog(
                CalibrationLogEntity(
                    type = type.name,
                    dateKey = currentTodayKey,
                    alivenessScore = alivenessScore,
                    summaryText = summaryText.trim(),
                    nextAdjustment = nextAdjustment.trim()
                )
            )
            if (type == CalibrationType.DAILY_EVENING && tomorrowLevers.isNotEmpty()) {
                val tomorrowKey = _currentDate.value.plusDays(1).toString()
                tomorrowLevers.filter { it.isNotBlank() }.take(3).forEach { title ->
                    dao.insertLever(DailyLeverEntity(title = title.trim(), dateKey = tomorrowKey))
                }
            }
            if (type == CalibrationType.MONTHLY_BOSS) {
                val game = dao.getLifeGame()
                if (game != null) {
                    val nextXp = game.xp + 100
                    dao.upsertLifeGame(
                        game.copy(xp = nextXp, level = nextXp / 100 + 1, updatedAt = System.currentTimeMillis())
                    )
                    LifeResetWidget.requestUpdate(app)
                }
            }
        }
    }

    fun updateSettings(
        autopilotEnabled: Boolean = _settings.value.autopilotEnabled,
        dailyPulseCount: Int = _settings.value.dailyPulseCount,
        jitterMinutes: Int = _settings.value.jitterMinutes,
        eveningHour: Int = _settings.value.eveningHour,
        eveningMinute: Int = _settings.value.eveningMinute
    ) {
        prefs.autopilotEnabled = autopilotEnabled
        prefs.dailyPulseCount = dailyPulseCount
        prefs.jitterMinutes = jitterMinutes
        prefs.eveningCalibrationHour = eveningHour
        prefs.eveningCalibrationMinute = eveningMinute

        _settings.value = _settings.value.copy(
            autopilotEnabled = autopilotEnabled,
            dailyPulseCount = dailyPulseCount,
            jitterMinutes = jitterMinutes,
            eveningHour = eveningHour,
            eveningMinute = eveningMinute
        )
        ReminderScheduler.scheduleDailyReminders(app, prefs)
    }

    fun setAppLock(enabled: Boolean, pin: String? = null) {
        if (pin != null) {
            prefs.appLockPin = pin
        }
        prefs.appLockEnabled = enabled && prefs.appLockPin.isNotBlank()
        _settings.value = _settings.value.copy(
            appLockEnabled = prefs.appLockEnabled,
            hasAppLockPin = prefs.appLockPin.isNotBlank()
        )
    }

    fun clearAppLock() {
        prefs.appLockEnabled = false
        prefs.appLockPin = ""
        _settings.value = _settings.value.copy(
            appLockEnabled = false,
            hasAppLockPin = false
        )
    }

    fun verifyPin(input: String): Boolean {
        return prefs.appLockPin.isNotBlank() && input == prefs.appLockPin
    }

    fun isAppLockRequired(): Boolean {
        return prefs.appLockEnabled && prefs.appLockPin.isNotBlank()
    }

    suspend fun buildMarkdownExport(): String {
        val game = dao.getLifeGame()
        val sessions = allSessions.value
        val logs = autopilotLogs.value
        val cals = calibrations.value
        val sb = StringBuilder()
        sb.appendLine("# 醒日 · 一日重启人生 个人档案导出")
        sb.appendLine("导出日期：${_currentDate.value}")
        sb.appendLine()

        if (game != null) {
            sb.appendLine("## 当前人生行动面板")
            sb.appendLine("- **等级与经验**：Lv.${game.level} (${game.xp} XP)")
            sb.appendLine("- **反愿景（绝不想活成的样子）**：${game.antiVision.ifBlank { "未填写" }}")
            sb.appendLine("- **一句话愿景**：${game.vision.ifBlank { "未填写" }}")
            if (game.identityDeclarations.isNotBlank()) {
                sb.appendLine("- **新身份宣言**：")
                game.identityDeclarations.lines().forEach { sb.appendLine("  - $it") }
            }
            sb.appendLine("- **1 年核心目标**：${game.oneYearGoal.ifBlank { "未填写" }}")
            sb.appendLine("- **本月重点攻坚**：${game.oneMonthProject.ifBlank { "未填写" }} (${game.oneMonthProgressPercent}%)")
            if (game.constraintsText.isNotBlank()) {
                sb.appendLine("- **日常底线规则**：")
                game.constraintsText.lines().filter { it.isNotBlank() }.forEach { sb.appendLine("  - $it") }
            }
            if (_recurringLevers.value.isNotEmpty()) {
                sb.appendLine("- **每日固定关键小事**：")
                _recurringLevers.value.forEach { sb.appendLine("  - $it") }
            }
            sb.appendLine()
        }

        if (sessions.isNotEmpty()) {
            sb.appendLine("## 人生重启日记录 (${sessions.size})")
            sessions.forEachIndexed { idx, s ->
                sb.appendLine("### 第 ${sessions.size - idx} 轮协议（阶段：${s.phase}）")
                if (s.chronicDissatisfaction.isNotBlank()) sb.appendLine("- 慢性不满：${s.chronicDissatisfaction}")
                if (s.threeComplaints.isNotBlank()) sb.appendLine("- 反复抱怨的 3 件事：${s.threeComplaints}")
                if (s.unbearableTruth.isNotBlank()) sb.appendLine("- 不敢告诉敬重之人的真相：${s.unbearableTruth}")
                if (s.antiVisionFiveYears.isNotBlank()) sb.appendLine("- 5 年后普通周二：${s.antiVisionFiveYears}")
                if (s.antiVisionTenYears.isNotBlank()) sb.appendLine("- 10 年后与生命尽头：${s.antiVisionTenYears}")
                if (s.oldIdentityAndCost.isNotBlank()) sb.appendLine("- 放弃的旧习惯与借口：${s.oldIdentityAndCost}")
                if (s.visionThreeYears.isNotBlank()) sb.appendLine("- 3 年后理想周二：${s.visionThreeYears}")
                if (s.eveningStuckReason.isNotBlank()) sb.appendLine("- 卡住的真正原因：${s.eveningStuckReason}")
                if (s.eveningTrueEnemy.isNotBlank()) sb.appendLine("- 真正的内在敌人：${s.eveningTrueEnemy}")
                sb.appendLine()
            }
        }

        if (logs.isNotEmpty()) {
            sb.appendLine("## 即时觉察记录 (${logs.size})")
            logs.forEach { log ->
                val dir = when (log.directionScore) {
                    1 -> "走向理想"
                    -1 -> "滑向厌恶"
                    else -> "停滞观望"
                }
                val def = if (log.isIdentityDefense) " · 自我防御" else ""
                sb.appendLine("- **${log.dateKey}** [$dir$def] ${log.promptQuestion}")
                if (log.responseText.isNotBlank()) sb.appendLine("  > ${log.responseText}")
            }
            sb.appendLine()
        }

        if (cals.isNotEmpty()) {
            sb.appendLine("## 周期复盘档案 (${cals.size})")
            cals.forEach { cal ->
                val label = runCatching { CalibrationType.valueOf(cal.type).label }.getOrDefault(cal.type)
                sb.appendLine("- **${cal.dateKey}** · $label · 鲜活感 ${cal.alivenessScore}/10")
                sb.appendLine("  - 总结：${cal.summaryText}")
                if (cal.nextAdjustment.isNotBlank()) sb.appendLine("  - 微调方向：${cal.nextAdjustment}")
            }
        }
        return sb.toString()
    }
}
