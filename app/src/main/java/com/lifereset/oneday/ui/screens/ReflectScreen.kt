package com.lifereset.oneday.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.lifereset.oneday.data.local.AutopilotLogEntity
import com.lifereset.oneday.data.local.CalibrationLogEntity
import com.lifereset.oneday.data.local.ConstraintCheckEntity
import com.lifereset.oneday.data.model.CalibrationType
import com.lifereset.oneday.notifications.NotificationHelper
import java.time.LocalDate
import com.lifereset.oneday.ui.LifeResetViewModel
import com.lifereset.oneday.ui.components.CompactPhotoButton
import com.lifereset.oneday.ui.components.FullScreenPhotoDialog
import com.lifereset.oneday.ui.components.HandwritingThumbnail
import com.lifereset.oneday.ui.components.JournalPromptField
import com.lifereset.oneday.ui.components.PaperCard
import com.lifereset.oneday.ui.components.PhotoThumbnailRow
import com.lifereset.oneday.ui.theme.PaperColors
import com.lifereset.oneday.util.HandwritingPhotoHelper
import java.io.File

@Composable
fun ReflectScreen(
    viewModel: LifeResetViewModel,
    initialPrompt: String? = null,
    initialSection: Int = 0
) {
    val context = LocalContext.current
    val autopilotLogs by viewModel.autopilotLogs.collectAsState()
    val calibrations by viewModel.calibrations.collectAsState()
    val allConstraints by viewModel.allConstraints.collectAsState()
    val allSessions by viewModel.allSessions.collectAsState()
    val isDay7Due by viewModel.isDay7AuditDue.collectAsState()
    val isMonthlyDue by viewModel.isMonthlyBossAuditDue.collectAsState()

    // 0: 即时觉察, 1: 周期复盘, 2: 手账档案
    var activeSection by remember(initialPrompt, initialSection) { mutableIntStateOf(initialSection) }

    var selectedPromptIndex by remember(initialPrompt) {
        val idx = if (initialPrompt != null) {
            NotificationHelper.autopilotPrompts.indexOf(initialPrompt).takeIf { it >= 0 } ?: 0
        } else 0
        mutableIntStateOf(idx)
    }
    var responseText by remember { mutableStateOf("") }
    var directionScore by remember { mutableIntStateOf(0) }
    var isDefense by remember { mutableStateOf(false) }
    var attachedPhotoPath by remember { mutableStateOf<String?>(null) }
    var reflectSavedHint by remember { mutableStateOf(false) }
    var reflectErrorHint by remember { mutableStateOf<String?>(null) }

    var selectedCalType by remember(isDay7Due, isMonthlyDue) {
        val defaultType = when {
            isMonthlyDue -> CalibrationType.MONTHLY_BOSS
            isDay7Due -> CalibrationType.DAY_7_AUDIT
            else -> CalibrationType.DAILY_EVENING
        }
        mutableStateOf(defaultType)
    }
    var alivenessScore by remember { mutableIntStateOf(7) }
    var calSummary by remember { mutableStateOf("") }
    var calAdjustment by remember { mutableStateOf("") }
    var tomorrowLever1 by remember { mutableStateOf("") }
    var tomorrowLever2 by remember { mutableStateOf("") }
    var calSavedHint by remember { mutableStateOf(false) }
    var calErrorHint by remember { mutableStateOf<String?>(null) }

    var previewPhoto by remember { mutableStateOf<String?>(null) }
    var pendingFile by remember { mutableStateOf<File?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingFile
        if (success && file != null) {
            attachedPhotoPath = file.absolutePath
        }
        pendingFile = null
    }

    val sessionPhotos = remember(allSessions) {
        allSessions.flatMap { it.morningPhotoPaths.split("|").filter { p -> p.isNotBlank() } }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperColors.IvoryBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "觉察与周期复盘",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "白天随时抓出惯性状态，晚上按周期复盘纠偏",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // 三段式切换栏
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    "即时觉察",
                    if (isDay7Due || isMonthlyDue) "周期复盘 · 待办" else "周期复盘",
                    "手账档案"
                )
                tabs.forEachIndexed { idx, label ->
                    val active = activeSection == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (active) PaperColors.ForestSage else PaperColors.ParchmentSurface
                            )
                            .clickable { activeSection = idx }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) PaperColors.PaperCard else PaperColors.InkCharcoal
                        )
                    }
                }
            }
        }

        when (activeSection) {
            // 1. 即时觉察
            0 -> {
                if (autopilotLogs.isNotEmpty()) {
                    item {
                        val towardIdeal = autopilotLogs.count { it.directionScore == 1 }
                        val towardHate = autopilotLogs.count { it.directionScore == -1 }
                        val defenseCount = autopilotLogs.count { it.isIdentityDefense }
                        PaperCard(containerColor = PaperColors.ParchmentSurface) {
                            Text("累计觉察统计", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "走向理想：$towardIdeal",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PaperColors.ForestSage
                                )
                                Text(
                                    text = "滑向厌恶：$towardHate",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PaperColors.Terracotta
                                )
                                Text(
                                    text = "识别借口：$defenseCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PaperColors.OchreGold
                                )
                            }
                        }
                    }
                }

                item {
                    val currentQuestion = NotificationHelper.autopilotPrompts[selectedPromptIndex]
                    PaperCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "60 秒即时觉察（收到提醒或走神时记一笔）",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.ForestSage
                            )
                            Text(
                                text = "换一个问题",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.OchreGold,
                                modifier = Modifier.clickable {
                                    selectedPromptIndex =
                                        (selectedPromptIndex + 1) % NotificationHelper.autopilotPrompts.size
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentQuestion,
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        JournalPromptField(
                            label = "诚实写下此刻的答案",
                            value = responseText,
                            onValueChange = {
                                responseText = it
                                reflectSavedHint = false
                            },
                            placeholder = "不要美化自己，写下旁观者会看到的真相"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("此刻你的行为方向：", style = MaterialTheme.typography.labelMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                -1 to "滑向厌恶",
                                0 to "停滞观望",
                                1 to "走向理想"
                            ).forEach { (score, label) ->
                                val active = directionScore == score
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                active && score == -1 -> PaperColors.TerracottaSoft
                                                active && score == 1 -> PaperColors.ForestSageSoft
                                                active -> PaperColors.OchreGoldSoft
                                                else -> PaperColors.ParchmentSurface
                                            }
                                        )
                                        .clickable { directionScore = score }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PaperColors.InkCharcoal
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { isDefense = !isDefense }
                            ) {
                                Checkbox(
                                    checked = isDefense,
                                    onCheckedChange = { isDefense = it },
                                    colors = CheckboxDefaults.colors(checkedColor = PaperColors.Terracotta)
                                )
                                Text(
                                    text = "刚才是在为旧习惯找借口",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            CompactPhotoButton(
                                photoCount = if (attachedPhotoPath != null) 1 else 0,
                                onCaptureClick = {
                                    val (file, uri: Uri) = HandwritingPhotoHelper.createPhotoFileAndUri(context, "reflect")
                                    pendingFile = file
                                    cameraLauncher.launch(uri)
                                }
                            )
                        }
                        if (attachedPhotoPath != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            PhotoThumbnailRow(photoPaths = listOfNotNull(attachedPhotoPath))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (responseText.isBlank() && attachedPhotoPath == null) {
                                    reflectErrorHint = "请先写下一点此刻的答案，或点击右侧相机附带手写照片再保存"
                                    return@Button
                                }
                                reflectErrorHint = null
                                viewModel.addAutopilotLog(
                                    question = currentQuestion,
                                    response = responseText,
                                    directionScore = directionScore,
                                    isIdentityDefense = isDefense,
                                    photoPath = attachedPhotoPath
                                )
                                responseText = ""
                                attachedPhotoPath = null
                                isDefense = false
                                reflectSavedHint = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                        ) {
                            Text("保存本次觉察")
                        }
                        if (reflectErrorHint != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = reflectErrorHint!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.Terracotta
                            )
                        }
                        if (reflectSavedHint) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "已保存至「手账档案」，继续保持清醒！",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.ForestSage
                            )
                        }
                    }
                }
            }

            // 2. 周期复盘
            1 -> {
                item {
                    PaperCard(containerColor = PaperColors.OchreGoldSoft.copy(alpha = 0.45f)) {
                        Text("周期复盘与纠偏", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "按不同周期检查方向是否跑偏，并顺手定好明天的关键小事。",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (isDay7Due || isMonthlyDue) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (isMonthlyDue) {
                                    "提示：今天是月末结算日，已自动为你选中「月末总结」。"
                                } else {
                                    "提示：距离重启已满 7 天，已自动为你选中「7天审计」。"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.Terracotta
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                CalibrationType.DAILY_EVENING,
                                CalibrationType.DAY_7_AUDIT,
                                CalibrationType.MONTHLY_BOSS
                            ).forEach { type ->
                                val active = selectedCalType == type
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (active) PaperColors.OchreGold else PaperColors.PaperCard
                                        )
                                        .clickable {
                                            selectedCalType = type
                                            calSavedHint = false
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) PaperColors.PaperCard else PaperColors.InkCharcoal
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "近期鲜活感评分：$alivenessScore / 10",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Slider(
                            value = alivenessScore.toFloat(),
                            onValueChange = { alivenessScore = it.toInt() },
                            valueRange = 1f..10f,
                            steps = 8,
                            colors = SliderDefaults.colors(
                                thumbColor = PaperColors.OchreGold,
                                activeTrackColor = PaperColors.OchreGold
                            )
                        )
                        JournalPromptField(
                            label = when (selectedCalType) {
                                CalibrationType.DAY_7_AUDIT -> "7 天变化审计：对比一周前，你真的在变成新的人了吗？"
                                CalibrationType.MONTHLY_BOSS -> "月末项目总结：本月重点攻坚收获了什么成果？（提交奖励 100 XP）"
                                else -> "今日真实反馈：什么行动让你感到有能量/充实？"
                            },
                            value = calSummary,
                            onValueChange = {
                                calSummary = it
                                calSavedHint = false
                            },
                            placeholder = "写下最真实的一两点感受即可"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        JournalPromptField(
                            label = "下一轮微调方向（明天/下周要改掉什么）",
                            value = calAdjustment,
                            onValueChange = { calAdjustment = it },
                            placeholder = "例如：把最重要的事放到早上第一小时做，不先看微信",
                            minLines = 1
                        )
                        if (selectedCalType == CalibrationType.DAILY_EVENING) {
                            Spacer(modifier = Modifier.height(10.dp))
                            JournalPromptField(
                                label = "顺手定好明天的关键小事 1（可选）",
                                value = tomorrowLever1,
                                onValueChange = { tomorrowLever1 = it },
                                placeholder = "明早醒来后直接出现在「今日」面板",
                                minLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            JournalPromptField(
                                label = "顺手定好明天的关键小事 2（可选）",
                                value = tomorrowLever2,
                                onValueChange = { tomorrowLever2 = it },
                                minLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (calSummary.isBlank()) {
                                    calErrorHint = "请先写下本次复盘的一两点真实感受再提交"
                                    return@Button
                                }
                                calErrorHint = null
                                viewModel.addCalibrationLog(
                                    type = selectedCalType,
                                    alivenessScore = alivenessScore,
                                    summaryText = calSummary,
                                    nextAdjustment = calAdjustment,
                                    tomorrowLevers = listOf(tomorrowLever1, tomorrowLever2)
                                )
                                calSummary = ""
                                calAdjustment = ""
                                tomorrowLever1 = ""
                                tomorrowLever2 = ""
                                calSavedHint = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.OchreGold)
                        ) {
                            Text("提交本次复盘")
                        }
                        if (calErrorHint != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = calErrorHint!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.Terracotta
                            )
                        }
                        if (calSavedHint) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "复盘已记录！若填写了明日小事，已同步添加到明日「今日」面板。",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.ForestSage
                            )
                        }
                    }
                }
            }

            // 3. 手账档案
            else -> {
                if (autopilotLogs.isNotEmpty() || calibrations.isNotEmpty() || allConstraints.isNotEmpty()) {
                    item {
                        TrendOverviewCard(
                            autopilotLogs = autopilotLogs,
                            calibrations = calibrations,
                            constraints = allConstraints
                        )
                    }
                }

                if (sessionPhotos.isEmpty() && autopilotLogs.isEmpty() && calibrations.isEmpty()) {
                    item {
                        PaperCard {
                            Text("暂无档案记录", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "你在「协议」页拍下的手写照片、在「即时觉察」和「周期复盘」写下的每一条记录，都会沉淀在这里方便随时回看。",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                if (sessionPhotos.isNotEmpty()) {
                    item {
                        PaperCard {
                            Text(
                                text = "重启日手写纸张档案 (${sessionPhotos.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(sessionPhotos) { path ->
                                    HandwritingThumbnail(path = path, onClick = { previewPhoto = path })
                                }
                            }
                        }
                    }
                }

                if (autopilotLogs.isNotEmpty()) {
                    item {
                        Text(
                            text = "历史觉察手账 (${autopilotLogs.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(autopilotLogs) { log ->
                        PaperCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = log.dateKey, style = MaterialTheme.typography.labelMedium)
                                val tag = when (log.directionScore) {
                                    1 -> "走向理想"
                                    -1 -> "滑向厌恶"
                                    else -> "停滞观望"
                                }
                                Text(
                                    text = if (log.isIdentityDefense) "$tag · 自我防御" else tag,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (log.directionScore == 1) PaperColors.ForestSage else PaperColors.Terracotta
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = log.promptQuestion,
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Serif
                            )
                            if (log.responseText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = log.responseText, style = MaterialTheme.typography.bodyLarge)
                            }
                            log.photoPath?.let { path ->
                                Spacer(modifier = Modifier.height(8.dp))
                                HandwritingThumbnail(path = path, onClick = { previewPhoto = path })
                            }
                        }
                    }
                }

                if (calibrations.isNotEmpty()) {
                    item {
                        Text(
                            text = "周期复盘档案 (${calibrations.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(calibrations) { cal ->
                        PaperCard(containerColor = PaperColors.ParchmentSurface) {
                            val label = runCatching { CalibrationType.valueOf(cal.type).label }.getOrDefault(cal.type)
                            Text(
                                text = "${cal.dateKey} · $label · 鲜活度 ${cal.alivenessScore}/10",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.OchreGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = cal.summaryText, style = MaterialTheme.typography.bodyLarge)
                            if (cal.nextAdjustment.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "微调方向：${cal.nextAdjustment}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    previewPhoto?.let { path ->
        FullScreenPhotoDialog(path = path, onDismiss = { previewPhoto = null })
    }
}

@Composable
private fun TrendOverviewCard(
    autopilotLogs: List<AutopilotLogEntity>,
    calibrations: List<CalibrationLogEntity>,
    constraints: List<ConstraintCheckEntity>
) {
    var rangeDays by remember { mutableIntStateOf(7) }
    val cutoff = remember(rangeDays) { LocalDate.now().minusDays((rangeDays - 1).toLong()).toString() }

    val rangeLogs = remember(autopilotLogs, cutoff) { autopilotLogs.filter { it.dateKey >= cutoff } }
    val rangeCals = remember(calibrations, cutoff) {
        calibrations.filter { it.dateKey >= cutoff }.sortedBy { it.dateKey }
    }
    val rangeConstraints = remember(constraints, cutoff) { constraints.filter { it.dateKey >= cutoff } }

    val avgAliveness = if (rangeCals.isNotEmpty()) {
        String.format("%.1f", rangeCals.map { it.alivenessScore }.average())
    } else {
        "--"
    }
    val idealRate = if (rangeLogs.isNotEmpty()) {
        "${(rangeLogs.count { it.directionScore == 1 } * 100 / rangeLogs.size)}%"
    } else {
        "--"
    }
    val keptRate = if (rangeConstraints.isNotEmpty()) {
        "${(rangeConstraints.count { it.kept } * 100 / rangeConstraints.size)}%"
    } else {
        "--"
    }

    PaperCard(containerColor = PaperColors.ParchmentSurface) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "清醒度与鲜活感趋势",
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(7 to "近 7 天", 30 to "近 30 天").forEach { (days, label) ->
                    val active = rangeDays == days
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) PaperColors.ForestSage else PaperColors.PaperCard)
                            .clickable { rangeDays = days }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) PaperColors.PaperCard else PaperColors.InkCharcoal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("平均鲜活感", style = MaterialTheme.typography.labelMedium)
                Text("$avgAliveness / 10", style = MaterialTheme.typography.titleMedium, color = PaperColors.OchreGold)
            }
            Column {
                Text("走向理想占比", style = MaterialTheme.typography.labelMedium)
                Text(idealRate, style = MaterialTheme.typography.titleMedium, color = PaperColors.ForestSage)
            }
            Column {
                Text("底线守约率", style = MaterialTheme.typography.labelMedium)
                Text(keptRate, style = MaterialTheme.typography.titleMedium, color = PaperColors.InkCharcoal)
            }
        }

        if (rangeCals.size >= 2) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("鲜活感评分走势（1–10 分）", style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(6.dp))
            val points = rangeCals.takeLast(14).map { it.alivenessScore.toFloat() }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
            ) {
                val padX = 12.dp.toPx()
                val padY = 10.dp.toPx()
                val w = (size.width - padX * 2).coerceAtLeast(1f)
                val h = (size.height - padY * 2).coerceAtLeast(1f)
                val stepX = w / (points.size - 1).coerceAtLeast(1)

                // 参考基线（5 分线）
                val midY = padY + h * (1f - (5f - 1f) / 9f)
                drawLine(
                    color = PaperColors.PaperBorder,
                    start = Offset(padX, midY),
                    end = Offset(size.width - padX, midY),
                    strokeWidth = 1.dp.toPx()
                )

                val path = Path()
                points.forEachIndexed { idx, score ->
                    val x = padX + idx * stepX
                    val y = padY + h * (1f - ((score - 1f) / 9f).coerceIn(0f, 1f))
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = PaperColors.ForestSage,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )
                points.forEachIndexed { idx, score ->
                    val x = padX + idx * stepX
                    val y = padY + h * (1f - ((score - 1f) / 9f).coerceIn(0f, 1f))
                    drawCircle(
                        color = PaperColors.OchreGold,
                        radius = 4.dp.toPx(),
                        center = Offset(x, y)
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "累计完成 2 次以上周期复盘后，这里会自动绘出你的鲜活感走势折线图。",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
