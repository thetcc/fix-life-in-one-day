package com.lifereset.oneday.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import com.lifereset.oneday.data.local.AutopilotLogEntity
import com.lifereset.oneday.data.local.ResetSessionEntity
import com.lifereset.oneday.data.model.ResetPhase
import com.lifereset.oneday.ui.LifeResetViewModel
import com.lifereset.oneday.ui.components.CompactPhotoButton
import com.lifereset.oneday.ui.components.JournalPromptField
import com.lifereset.oneday.ui.components.PaperCard
import com.lifereset.oneday.ui.components.PhotoThumbnailRow
import com.lifereset.oneday.ui.components.ProtocolExampleDialog
import com.lifereset.oneday.ui.theme.PaperColors
import com.lifereset.oneday.util.HandwritingPhotoHelper
import kotlinx.coroutines.delay
import java.io.File
import java.time.LocalTime

@Composable
fun ProtocolScreen(
    viewModel: LifeResetViewModel,
    onCompletedToDashboard: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val context = LocalContext.current
    val sessionState by viewModel.latestSession.collectAsState()
    val gameState by viewModel.lifeGame.collectAsState()
    val todayLogs by viewModel.todayAutopilotLogs.collectAsState()

    var showExampleMorning by remember { mutableStateOf<Boolean?>(null) }

    var selectedTab by remember(sessionState?.id) {
        val session = sessionState
        val hasMorningContent = session != null && listOf(
            session.chronicDissatisfaction,
            session.threeComplaints,
            session.antiVisionFiveYears,
            session.visionThreeYears
        ).any { it.isNotBlank() }

        val initial = when {
            session == null -> 0
            !hasMorningContent -> 0
            session.phase == ResetPhase.DAYTIME.name -> 1
            session.phase == ResetPhase.EVENING.name -> 2
            else -> 0
        }
        mutableIntStateOf(initial)
    }

    var timerSeconds by remember { mutableIntStateOf(20 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSeconds > 0) {
            delay(1000L)
            timerSeconds -= 1
        }
        if (timerSeconds == 0) timerRunning = false
    }

    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingPhotoFile
        val currentSession = sessionState
        if (success && file != null && currentSession != null) {
            viewModel.appendMorningHandwritingPhoto(currentSession, file.absolutePath)
        }
        pendingPhotoFile = null
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PaperColors.IvoryBackground),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "人生重启日",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = "花一天时间梳理现状、定下新规则，生成你的「今日」行动面板",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = "使用指南",
                        tint = PaperColors.InkSepia
                    )
                }
            }
        }

        if (sessionState == null) {
            item {
                PaperCard {
                    Text(
                        text = "准备开始你的人生重启日",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "先花 20 分钟做一次深度自我挖掘，白天通过提醒打断惯性，晚上把思考浓缩成每天 2–3 件关键小事与底线规则。",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.startNewResetSession() },
                        colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                    ) {
                        Text("开启第一天重启记录")
                    }
                }
            }
        } else {
            val session = sessionState!!

            if (session.phase == ResetPhase.COMPLETED.name && gameState != null) {
                item {
                    PaperCard(
                        containerColor = PaperColors.ForestSageSoft.copy(alpha = 0.55f),
                        borderColor = PaperColors.ForestSage.copy(alpha = 0.3f)
                    ) {
                        Text(
                            text = "本轮协议已生效",
                            style = MaterialTheme.typography.titleMedium,
                            color = PaperColors.ForestSage
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "你的人生规则已经生成，平时请主要使用「今日」完成关键小事、在「觉察」记录状态与复盘。你可以随时在此回看记录，或在「设置」中开启新一轮季度重启。",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = onCompletedToDashboard) {
                            Text("回到「今日」面板", color = PaperColors.ForestSage)
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("1. 早晨·挖掘", "2. 白天·打断", "3. 晚上·定规则").forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (active) PaperColors.ForestSage else PaperColors.ParchmentSurface
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) PaperColors.PaperCard else PaperColors.InkCharcoal
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> item {
                    MorningExcavationSection(
                        session = session,
                        timerSeconds = timerSeconds,
                        timerRunning = timerRunning,
                        onToggleTimer = { timerRunning = !timerRunning },
                        onResetTimer = {
                            timerRunning = false
                            timerSeconds = 20 * 60
                        },
                        onCapturePhoto = {
                            val (file, uri: Uri) = HandwritingPhotoHelper.createPhotoFileAndUri(context, "morning")
                            pendingPhotoFile = file
                            cameraLauncher.launch(uri)
                        },
                        onShowExample = { showExampleMorning = true },
                        onSaveSession = { updated -> viewModel.updateResetSession(updated) },
                        onNextPhase = { updated ->
                            viewModel.updateResetSession(updated)
                            viewModel.advanceSessionPhase(updated, ResetPhase.DAYTIME)
                            selectedTab = 1
                        }
                    )
                }

                1 -> item {
                    DaytimeInterruptSection(
                        todayLogsCount = todayLogs.size,
                        onGoEvening = {
                            viewModel.advanceSessionPhase(session, ResetPhase.EVENING)
                            selectedTab = 2
                        }
                    )
                }

                2 -> item {
                    EveningSynthesisSection(
                        session = session,
                        todayLogs = todayLogs,
                        onShowExample = { showExampleMorning = false },
                        onLaunchGame = { updated, constraints, levers, startTomorrow ->
                            viewModel.updateResetSession(updated)
                            viewModel.launchLifeGameFromSession(
                                session = updated,
                                constraintsText = constraints,
                                initialLevers = levers,
                                startTomorrow = startTomorrow
                            )
                            onCompletedToDashboard()
                        }
                    )
                }
            }
        }
    }

    showExampleMorning?.let { isMorning ->
        ProtocolExampleDialog(
            isMorning = isMorning,
            onDismiss = { showExampleMorning = null }
        )
    }
}

@Composable
private fun MorningExcavationSection(
    session: ResetSessionEntity,
    timerSeconds: Int,
    timerRunning: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onCapturePhoto: () -> Unit,
    onShowExample: () -> Unit,
    onSaveSession: (ResetSessionEntity) -> Unit,
    onNextPhase: (ResetSessionEntity) -> Unit
) {
    var morningStep by remember(session.id) { mutableIntStateOf(0) }

    var dissatisfaction by remember(session.id) { mutableStateOf(session.chronicDissatisfaction) }
    var complaints by remember(session.id) { mutableStateOf(session.threeComplaints) }
    var unbearableTruth by remember(session.id) { mutableStateOf(session.unbearableTruth) }
    var antiFive by remember(session.id) { mutableStateOf(session.antiVisionFiveYears) }
    var antiTen by remember(session.id) { mutableStateOf(session.antiVisionTenYears) }
    var oldIdentity by remember(session.id) { mutableStateOf(session.oldIdentityAndCost) }
    var visionThree by remember(session.id) { mutableStateOf(session.visionThreeYears) }
    // 减法 2：将 3 个独立宣言框精简为 1 个多行输入框（每行一条）
    var identityCombined by remember(session.id) {
        val merged = listOf(
            session.identityStatementOne,
            session.identityStatementTwo,
            session.identityStatementThree
        ).filter { it.isNotBlank() }.joinToString("\n")
        mutableStateOf(merged)
    }
    var firstAction by remember(session.id) { mutableStateOf(session.firstSmallAction) }

    fun buildUpdated(): ResetSessionEntity {
        val lines = identityCombined.lines().map { it.trim() }.filter { it.isNotBlank() }
        return session.copy(
            chronicDissatisfaction = dissatisfaction,
            threeComplaints = complaints,
            unbearableTruth = unbearableTruth,
            antiVisionFiveYears = antiFive,
            antiVisionTenYears = antiTen,
            oldIdentityAndCost = oldIdentity,
            visionThreeYears = visionThree,
            identityStatementOne = lines.getOrElse(0) { "" },
            identityStatementTwo = lines.getOrElse(1) { "" },
            identityStatementThree = lines.getOrElse(2) { "" },
            firstSmallAction = firstAction
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        PaperCard(containerColor = PaperColors.ParchmentSurface) {
            val mins = timerSeconds / 60
            val secs = timerSeconds % 60
            val photos = session.morningPhotoPaths.split("|").filter { it.isNotBlank() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text("早晨深度思考计时（20 分钟）", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = String.format("%02d:%02d", mins, secs),
                        style = MaterialTheme.typography.headlineMedium,
                        color = PaperColors.ForestSage
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 减法 1：紧凑相机图标按钮，按需拍照
                    CompactPhotoButton(
                        photoCount = photos.size,
                        onCaptureClick = onCapturePhoto
                    )
                    OutlinedButton(
                        onClick = onToggleTimer,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(if (timerRunning) "暂停" else "开始", maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = onResetTimer,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("重置", maxLines = 1, softWrap = false)
                    }
                }
            }
            if (photos.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                PhotoThumbnailRow(photoPaths = photos)
            }
        }

        // 3 步向导进度条
        val stepTitles = listOf(
            "第 1/3 步 · 直面当前痛苦",
            "第 2/3 步 · 构建反愿景（绝不想活成的样子）",
            "第 3/3 步 · 理想生活切片与行动起点"
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stepTitles[morningStep],
                    style = MaterialTheme.typography.titleMedium,
                    color = PaperColors.ForestSage,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (0..2).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (morningStep == idx) PaperColors.ForestSage else PaperColors.ParchmentSurface
                                )
                                .clickable {
                                    onSaveSession(buildUpdated())
                                    morningStep = idx
                                }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${idx + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (morningStep == idx) PaperColors.PaperCard else PaperColors.InkCharcoal
                            )
                        }
                    }
                }
            }
            LinearProgressIndicator(
                progress = { (morningStep + 1) / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = PaperColors.ForestSage,
                trackColor = PaperColors.ParchmentSurface
            )
        }

        when (morningStep) {
            0 -> {
                PaperCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "第一步 · 直面当前痛苦",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "看个例子",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.OchreGold,
                            modifier = Modifier.clickable(onClick = onShowExample)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "只有先看清自己正在忍受什么，改变才会有真实动力。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "1. 你长期忍受、却一直没去解决的慢性不满是什么？",
                        value = dissatisfaction,
                        onValueChange = { dissatisfaction = it },
                        placeholder = "例如：每天熬夜刷手机到 1 点，第二天昏沉后悔，却周而复始"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "2. 过去一年你反复抱怨却从未改变的 3 件事",
                        value = complaints,
                        onValueChange = { complaints = it },
                        placeholder = "写出 3 件你嘴上抱怨、实际却在用拖延维持现状的事",
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "3. 关于你现状的哪个真相，是你最不敢告诉敬重之人的？",
                        value = unbearableTruth,
                        onValueChange = { unbearableTruth = it },
                        placeholder = "例如：其实我并不是没时间，而是害怕努力后发现自己依然平庸"
                    )
                }
            }

            1 -> {
                PaperCard(
                    containerColor = PaperColors.TerracottaSoft.copy(alpha = 0.55f),
                    borderColor = PaperColors.Terracotta.copy(alpha = 0.3f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "第二步 · 构建反愿景（失败底线）",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "看个例子",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.Terracotta,
                            modifier = Modifier.clickable(onClick = onShowExample)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "把“不改变的后果”具象化，它会成为你不想退回的底线。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "4. 如果未来 5 年一切照旧，描述一个普通周二",
                        value = antiFive,
                        onValueChange = { antiFive = it },
                        placeholder = "写清醒来地点、身体感受、白天工作状态、晚上 10 点的情绪",
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "5. 推演到 10 年后与生命尽头：你错过了什么？",
                        value = antiTen,
                        onValueChange = { antiTen = it },
                        placeholder = "一直躲在“安全但麻木”的生活里，最后最遗憾什么？",
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "6. 你必须放弃哪个旧习惯/旧人设？最常用的逃避借口是什么？",
                        value = oldIdentity,
                        onValueChange = { oldIdentity = it },
                        placeholder = "例如：放弃“等准备好了再开始”的完美主义人设"
                    )
                }
            }

            else -> {
                PaperCard(
                    containerColor = PaperColors.ForestSageSoft.copy(alpha = 0.6f),
                    borderColor = PaperColors.ForestSage.copy(alpha = 0.3f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "第三步 · 未来生活切片与行动起点",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "看个例子",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.ForestSage,
                            modifier = Modifier.clickable(onClick = onShowExample)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "先不考虑现实阻力，画出你真正想过的一天，并定下第一件小事。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "7. 3 年后理想生活的一个普通周二是怎样的？",
                        value = visionThree,
                        onValueChange = { visionThree = it },
                        placeholder = "几点自然醒、做什么工作、和谁相处、晚上带着什么心情入睡",
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "8. 新身份宣言（1–3 句，每行一条：我就是那种……的人）",
                        value = identityCombined,
                        onValueChange = { identityCombined = it },
                        placeholder = "例如：\n我就是那种每天先完成核心输出再看手机的人\n我就是那种遇到困难先做最小版本的人",
                        minLines = 3
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    JournalPromptField(
                        label = "9. 如果今天已经是这样的人，本周我会做的第一件具体小事是什么？",
                        value = firstAction,
                        onValueChange = { firstAction = it },
                        placeholder = "例如：今天花 30 分钟写出个人项目的第一页草稿",
                        minLines = 1
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (morningStep > 0) {
                OutlinedButton(
                    onClick = {
                        onSaveSession(buildUpdated())
                        morningStep -= 1
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("上一步")
                }
            } else {
                OutlinedButton(
                    onClick = { onSaveSession(buildUpdated()) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("暂存草稿")
                }
            }

            if (morningStep < 2) {
                Button(
                    onClick = {
                        onSaveSession(buildUpdated())
                        morningStep += 1
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                ) {
                    Text("下一步")
                }
            } else {
                Button(
                    onClick = { onNextPhase(buildUpdated()) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                ) {
                    Text("完成早晨 · 进入白天")
                }
            }
        }
    }
}

@Composable
private fun DaytimeInterruptSection(
    todayLogsCount: Int,
    onGoEvening: () -> Unit
) {
    PaperCard {
        Text("白天 · 打断惯性状态", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "系统已为你激活重启日 6 次随机提醒（约 11:00 / 13:30 / 15:15 / 17:00 / 19:30 / 21:00；完成后会自动降回日常 3 次/天）。今日已记录 $todayLogsCount / 6 次。",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text("散步 / 通勤时可以顺便自问：", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "• 如果不再在乎别人怎么看我，我现在最想做什么？\n• 我今天有没有用“忙忙碌碌的假安全感”逃避真正重要的事？\n• 明天我能做到的最小改变是什么？",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onGoEvening,
            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.OchreGold)
        ) {
            Text("已到傍晚，前往制定规则")
        }
    }
}

@Composable
private fun EveningSynthesisSection(
    session: ResetSessionEntity,
    todayLogs: List<AutopilotLogEntity>,
    onShowExample: () -> Unit,
    onLaunchGame: (ResetSessionEntity, String, List<String>, Boolean) -> Unit
) {
    var stuckReason by remember(session.id) { mutableStateOf(session.eveningStuckReason) }
    var trueEnemy by remember(session.id) { mutableStateOf(session.eveningTrueEnemy) }
    var antiOneLine by remember(session.id) { mutableStateOf(session.eveningAntiVisionOneLine) }
    var visionOneLine by remember(session.id) { mutableStateOf(session.eveningVisionOneLine) }
    var oneYear by remember(session.id) { mutableStateOf(session.oneYearLens) }
    var oneMonth by remember(session.id) { mutableStateOf(session.oneMonthLens) }
    var constraints by remember { mutableStateOf("上午 10 点前不刷短视频\n23:30 前手机放客厅充电") }
    var leverOne by remember { mutableStateOf(session.firstSmallAction) }
    var leverTwo by remember { mutableStateOf("") }
    var leverThree by remember { mutableStateOf("") }
    // 修复断层 2：晚上 18:00 后默认从明天开始执行初始小事
    var startTomorrow by remember { mutableStateOf(LocalTime.now().hour >= 18) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (todayLogs.isNotEmpty()) {
            PaperCard(containerColor = PaperColors.ParchmentSurface) {
                Text(
                    text = "今日白天觉察回顾 (${todayLogs.size} 条)",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                todayLogs.take(6).forEach { log ->
                    Text(
                        text = "• ${log.promptQuestion}\n  答：${log.responseText.ifBlank { "（手写照片留档）" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        PaperCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "晚上 · 总结核心洞察",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "看个例子",
                    style = MaterialTheme.typography.labelMedium,
                    color = PaperColors.OchreGold,
                    modifier = Modifier.clickable(onClick = onShowExample)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "把早晨和白天的思考浓缩成几句大白话，下面会直接同步到「今日」面板。",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "1. 我一直卡住的真正原因是：",
                value = stuckReason,
                onValueChange = { stuckReason = it },
                placeholder = "例如：总想等状态完美再动手，用刷手机逃避开始的焦虑",
                minLines = 1
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "2. 我真正的敌人（最害人的潜意识念头）是：",
                value = trueEnemy,
                onValueChange = { trueEnemy = it },
                placeholder = "例如：“如果一次做不好，不如先不做”",
                minLines = 1
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "3. 一句话反愿景（绝不想活成的样子）：",
                value = antiOneLine,
                onValueChange = { antiOneLine = it },
                placeholder = "例如：绝不让 5 年后的自己还在讨厌的岗位上靠短视频麻痹自己"
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "4. 一句话愿景（我正在成为什么样的人）：",
                value = visionOneLine,
                onValueChange = { visionOneLine = it },
                placeholder = "例如：我正在成为精力充沛、每天稳定产出硬核作品的人"
            )
        }

        PaperCard {
            Text("搭建你的人生规则（6 个核心组件）", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "以下关键小事会自动保存为「每日固定小事」，以后每天醒来都会自动出现在「今日」面板中。",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "1 年核心目标（年度里程碑）：12 个月后哪个结果能证明你变了？",
                value = oneYear,
                onValueChange = { oneYear = it },
                placeholder = "例如：独立产品上线并跑通副业收入，体脂降到 18%"
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "本月重点攻坚（本月必成项目）：这 30 天要啃下的具体项目",
                value = oneMonth,
                onValueChange = { oneMonth = it },
                placeholder = "例如：完成核心功能开发并发布第一个内测版"
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "每日固定关键小事 1（每天只聚焦 2–3 件最有效的小事）",
                value = leverOne,
                onValueChange = { leverOne = it },
                placeholder = "例如：早上先专注推进核心项目 60 分钟再看消息",
                minLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            JournalPromptField(
                label = "每日固定关键小事 2",
                value = leverTwo,
                onValueChange = { leverTwo = it },
                placeholder = "例如：晚饭后快走或力量训练 30 分钟",
                minLines = 1
            )
            Spacer(modifier = Modifier.height(8.dp))
            JournalPromptField(
                label = "每日固定关键小事 3（可选）",
                value = leverThree,
                onValueChange = { leverThree = it },
                placeholder = "可选，不贪多，每天 2–3 件即可",
                minLines = 1
            )
            Spacer(modifier = Modifier.height(10.dp))
            JournalPromptField(
                label = "日常底线规则（约束边界，每行一条）",
                value = constraints,
                onValueChange = { constraints = it },
                minLines = 3
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { startTomorrow = !startTomorrow }
            ) {
                Checkbox(
                    checked = startTomorrow,
                    onCheckedChange = { startTomorrow = it },
                    colors = CheckboxDefaults.colors(checkedColor = PaperColors.ForestSage)
                )
                Text(
                    text = "从明天开始执行这些关键小事（避免今晚被记为未完成）",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    val updated = session.copy(
                        eveningStuckReason = stuckReason,
                        eveningTrueEnemy = trueEnemy,
                        eveningAntiVisionOneLine = antiOneLine,
                        eveningVisionOneLine = visionOneLine,
                        oneYearLens = oneYear,
                        oneMonthLens = oneMonth
                    )
                    onLaunchGame(updated, constraints, listOf(leverOne, leverTwo, leverThree), startTomorrow)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
            ) {
                Text("生成并开启「今日」行动面板")
            }
        }
    }
}
