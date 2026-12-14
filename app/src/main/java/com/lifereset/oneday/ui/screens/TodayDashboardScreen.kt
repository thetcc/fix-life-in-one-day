package com.lifereset.oneday.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.lifereset.oneday.data.local.DailyLeverEntity
import com.lifereset.oneday.data.local.LifeGameEntity
import com.lifereset.oneday.data.model.ResetPhase
import com.lifereset.oneday.ui.LifeResetViewModel
import com.lifereset.oneday.ui.components.AntiVisionSosDialog
import com.lifereset.oneday.ui.components.FocusTimerDialog
import com.lifereset.oneday.ui.components.PaperCard
import com.lifereset.oneday.ui.theme.PaperColors

@Composable
fun TodayDashboardScreen(
    viewModel: LifeResetViewModel,
    onNavigateToProtocol: () -> Unit,
    onNavigateToReflect: () -> Unit,
    onOpenHelp: () -> Unit
) {
    val todayKey by viewModel.todayKey.collectAsState()
    val game by viewModel.lifeGame.collectAsState()
    val latestSession by viewModel.latestSession.collectAsState()
    val todayLogs by viewModel.todayAutopilotLogs.collectAsState()
    val daysSinceReset by viewModel.daysSinceReset.collectAsState()
    val recurringLevers by viewModel.recurringLevers.collectAsState()
    val levers by viewModel.todayLevers.collectAsState()
    val yesterdayIncomplete by viewModel.yesterdayIncompleteLevers.collectAsState()
    val constraintChecks by viewModel.todayConstraints.collectAsState()
    val isDay7Due by viewModel.isDay7AuditDue.collectAsState()
    val isMonthlyDue by viewModel.isMonthlyBossAuditDue.collectAsState()

    var showAddLeverDialog by remember { mutableStateOf(false) }
    var newLeverTitle by remember { mutableStateOf("") }
    var newLeverRecurring by remember { mutableStateOf(false) }
    var showRecurringDialog by remember { mutableStateOf(false) }
    var showEditGameDialog by remember { mutableStateOf(false) }
    var showSosDialog by remember { mutableStateOf(false) }
    var focusTargetLever by remember { mutableStateOf<DailyLeverEntity?>(null) }
    var brokenConstraintTarget by remember { mutableStateOf<String?>(null) }
    var procrastinationTarget by remember { mutableStateOf<DailyLeverEntity?>(null) }
    var defenseNote by remember { mutableStateOf("") }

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "醒日 · 今日行动面板",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = if (game != null && daysSinceReset > 0) {
                            "$todayKey · 重启第 $daysSinceReset 天"
                        } else {
                            todayKey
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (game != null) {
                        val activeG = game!!
                        val levelProgress = (activeG.xp % 100) / 100f
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(PaperColors.OchreGoldSoft)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "Lv.${activeG.level} · ${activeG.xp % 100}/100",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.OchreGold
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { levelProgress },
                                modifier = Modifier
                                    .width(64.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = PaperColors.OchreGold,
                                trackColor = PaperColors.PaperCard
                            )
                        }
                        IconButton(
                            onClick = { showEditGameDialog = true },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "编辑规则",
                                tint = PaperColors.InkSepia
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenHelp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "使用指南",
                            tint = PaperColors.InkSepia
                        )
                    }
                }
            }
        }

        if (isDay7Due) {
            item {
                PaperCard(
                    containerColor = PaperColors.OchreGoldSoft,
                    borderColor = PaperColors.OchreGold
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = PaperColors.OchreGold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "第 7 天身份审计已到",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "距离你启动重启协议已满 7 天。去问自己一次：我是否变成了新的人？",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onNavigateToReflect,
                        colors = ButtonDefaults.buttonColors(containerColor = PaperColors.OchreGold)
                    ) {
                        Text("开始第 7 天审计")
                    }
                }
            }
        }

        if (isMonthlyDue) {
            item {
                PaperCard(
                    containerColor = PaperColors.ForestSageSoft,
                    borderColor = PaperColors.ForestSage
                ) {
                    Text(
                        text = "月末 Boss 战结算提醒",
                        style = MaterialTheme.typography.titleMedium,
                        color = PaperColors.ForestSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "今天是本月最后一天。前往「觉察」页完成月度结算，收获 100 XP 并规划下月项目。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onNavigateToReflect) {
                        Text("前往月度结算", color = PaperColors.ForestSage)
                    }
                }
            }
        }

        // 昨日未完成杠杆：温和的目的论拖延诊断卡
        if (yesterdayIncomplete.isNotEmpty()) {
            item {
                PaperCard(
                    containerColor = PaperColors.ParchmentSurface,
                    borderColor = PaperColors.OchreGold.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "昨日未完成小事 · 诚实复盘",
                        style = MaterialTheme.typography.titleMedium,
                        color = PaperColors.InkCharcoal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "拖延不是懒惰，而是在服务某种隐藏的自我保护。你可以顺延到今天，或诚实记录背后的真实动机：",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    yesterdayIncomplete.forEach { lever ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "• ${lever.title}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (lever.consecutiveSkippedDays >= 2) {
                                    Text(
                                        text = "已连续推迟 ${lever.consecutiveSkippedDays} 天：是在逃避什么，还是它其实不重要？",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PaperColors.Terracotta
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { viewModel.carryOverLeverToToday(lever) }) {
                                    Text("顺延今日", color = PaperColors.ForestSage)
                                }
                                TextButton(onClick = { procrastinationTarget = lever }) {
                                    Text("归因", color = PaperColors.Terracotta)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (game == null) {
            val inProgressSession = latestSession?.takeIf { it.phase != ResetPhase.COMPLETED.name }
            item {
                if (inProgressSession != null) {
                    val phaseStep = when (inProgressSession.phase) {
                        ResetPhase.DAYTIME.name -> 2
                        ResetPhase.EVENING.name -> 3
                        else -> 1
                    }
                    PaperCard(
                        containerColor = PaperColors.ForestSageSoft.copy(alpha = 0.55f),
                        borderColor = PaperColors.ForestSage.copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = "重启日进行中（第 $phaseStep/3 阶段）",
                            style = MaterialTheme.typography.titleLarge,
                            color = PaperColors.ForestSage
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { phaseStep / 3f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = PaperColors.ForestSage,
                            trackColor = PaperColors.PaperCard
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "• 1. 早晨心理挖掘：${if (phaseStep > 1) "已完成" else "进行中"}\n" +
                                "• 2. 白天打断惯性：今日已觉察 ${todayLogs.size}/6 次\n" +
                                "• 3. 晚上制定规则：${if (phaseStep == 3) "待生成行动面板" else "待开始"}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onNavigateToProtocol,
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                        ) {
                            Text("继续当前重启阶段")
                        }
                    }
                } else {
                    PaperCard {
                        Text(
                            text = "你还没有开启自己的人生行动面板",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "使用方式很简单：\n1. 第 1 天：点击下方前往「协议」，花一天梳理痛苦、目标与底线规则。\n2. 第 2 天起：每天只需看「今日」，完成 2–3 件关键小事并守住底线。\n3. 随时/每晚：在「觉察」记录走神状态与每日复盘。",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = onNavigateToProtocol,
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                        ) {
                            Text("开启我的人生重启日")
                        }
                    }
                }
            }
        } else {
            val activeGame = game!!

            item {
                PaperCard(
                    containerColor = PaperColors.TerracottaSoft,
                    borderColor = PaperColors.Terracotta.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "失败代价 · 反愿景 (Anti-Vision)",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.Terracotta
                        )
                        Text(
                            text = "想摆烂？清醒 15s",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.PaperCard,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(PaperColors.Terracotta)
                                .clickable { showSosDialog = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeGame.antiVision.ifBlank { "尚未填写反愿景" },
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = FontFamily.Serif
                    )
                }
            }

            item {
                PaperCard(
                    containerColor = PaperColors.ForestSageSoft,
                    borderColor = PaperColors.ForestSage.copy(alpha = 0.35f)
                ) {
                    Text(
                        text = "胜利条件 · 愿景与身份宣言",
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperColors.ForestSage
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeGame.vision.ifBlank { "尚未填写愿景" },
                        style = MaterialTheme.typography.bodyLarge,
                        fontFamily = FontFamily.Serif
                    )
                    if (activeGame.identityDeclarations.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = activeGame.identityDeclarations,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PaperColors.ForestSage
                        )
                    }
                }
            }

            item {
                PaperCard {
                    Text(
                        text = "1 年核心目标（年度里程碑）",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeGame.oneYearGoal.ifBlank { "尚未设定 1 年目标" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "本月重点攻坚",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.OchreGold
                        )
                        Text(
                            text = "${activeGame.oneMonthProgressPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.OchreGold
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeGame.oneMonthProject.ifBlank { "尚未设定本月项目" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { activeGame.oneMonthProgressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = PaperColors.OchreGold,
                        trackColor = PaperColors.ParchmentSurface
                    )
                    Slider(
                        value = activeGame.oneMonthProgressPercent.toFloat(),
                        onValueChange = {
                            viewModel.updateLifeGame(
                                activeGame.copy(oneMonthProgressPercent = it.toInt())
                            )
                        },
                        valueRange = 0f..100f,
                        colors = SliderDefaults.colors(
                            thumbColor = PaperColors.OchreGold,
                            activeTrackColor = PaperColors.OchreGold
                        )
                    )
                }
            }

            item {
                PaperCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "今日关键小事",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "每天只聚焦 2–3 件真正推动改变的小事",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { showRecurringDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "固定模板(${recurringLevers.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PaperColors.OchreGold
                                )
                            }
                            IconButton(onClick = { showAddLeverDialog = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "添加今日关键小事",
                                    tint = PaperColors.ForestSage
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    if (levers.isEmpty()) {
                        Text(
                            text = "今天还没有安排杠杆行动，点击右上角 + 添加。",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        levers.forEach { lever ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleLever(lever) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (lever.isCompleted) {
                                        Icons.Outlined.CheckCircle
                                    } else {
                                        Icons.Outlined.RadioButtonUnchecked
                                    },
                                    contentDescription = null,
                                    tint = if (lever.isCompleted) PaperColors.ForestSage else PaperColors.InkSepia,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = lever.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        textDecoration = if (lever.isCompleted) {
                                            TextDecoration.LineThrough
                                        } else {
                                            TextDecoration.None
                                        }
                                    ),
                                    color = if (lever.isCompleted) PaperColors.InkSepia else PaperColors.InkCharcoal,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!lever.isCompleted) {
                                    IconButton(
                                        onClick = { focusTargetLever = lever },
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.PlayCircleOutline,
                                            contentDescription = "开始专注计时",
                                            tint = PaperColors.ForestSage,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteLever(lever.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "删除",
                                        tint = PaperColors.InkSepia.copy(alpha = 0.6f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val constraints = activeGame.constraintsText
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotBlank() }

            if (constraints.isNotEmpty()) {
                item {
                    PaperCard {
                        Text(
                            text = "游戏规则 · 约束边界",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "限制催生创造力：今天守住你的底线了吗？",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        constraints.forEach { rule ->
                            val check = constraintChecks.find { it.constraintText == rule }
                            val isKept = check?.kept ?: true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "• $rule",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.recordConstraintStatus(rule, kept = true) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (check != null && isKept) PaperColors.ForestSageSoft else PaperColors.PaperCard,
                                            contentColor = PaperColors.ForestSage
                                        )
                                    ) {
                                        Text("守约", style = MaterialTheme.typography.labelMedium)
                                    }
                                    OutlinedButton(
                                        onClick = { brokenConstraintTarget = rule },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (check != null && !isKept) PaperColors.TerracottaSoft else PaperColors.PaperCard,
                                            contentColor = PaperColors.Terracotta
                                        )
                                    ) {
                                        Text("破戒", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddLeverDialog) {
        AlertDialog(
            onDismissRequest = { showAddLeverDialog = false },
            containerColor = PaperColors.PaperCard,
            title = { Text("新增今日关键小事") },
            text = {
                Column {
                    if (levers.size >= 3) {
                        Text(
                            text = "提示：你今天已有 ${levers.size} 件小事了。建议每天只聚焦 2–3 件真正推动进度的小事，贪多反而容易放弃。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PaperColors.OchreGold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = newLeverTitle,
                        onValueChange = { newLeverTitle = it },
                        placeholder = { Text("例如：写 300 字核心思考 / 完成 1 次深度训练") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { newLeverRecurring = !newLeverRecurring }
                    ) {
                        Checkbox(
                            checked = newLeverRecurring,
                            onCheckedChange = { newLeverRecurring = it },
                            colors = CheckboxDefaults.colors(checkedColor = PaperColors.ForestSage)
                        )
                        Text(
                            text = "设为每日固定小事（以后每天自动出现）",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addDailyLever(newLeverTitle, saveAsRecurring = newLeverRecurring)
                        newLeverTitle = ""
                        newLeverRecurring = false
                        showAddLeverDialog = false
                    }
                ) {
                    Text("添加", color = PaperColors.ForestSage)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddLeverDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showRecurringDialog) {
        var templateText by remember(recurringLevers) {
            mutableStateOf(recurringLevers.joinToString("\n"))
        }
        AlertDialog(
            onDismissRequest = { showRecurringDialog = false },
            containerColor = PaperColors.PaperCard,
            title = { Text("每日固定关键小事模板") },
            text = {
                Column {
                    Text(
                        text = "每行写 1 件（建议 2–3 件）。每天打开 App 时会自动生成到「今日」面板，无需每天重复输入。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = templateText,
                        onValueChange = { templateText = it },
                        placeholder = { Text("早上专注核心项目 60 分钟\n晚饭后快走 30 分钟") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveRecurringLevers(templateText.lines())
                        showRecurringDialog = false
                    }
                ) {
                    Text("保存模板", color = PaperColors.ForestSage)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecurringDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    if (showSosDialog && game != null) {
        AntiVisionSosDialog(
            antiVision = game!!.antiVision,
            identityDeclarations = game!!.identityDeclarations,
            onDismiss = { showSosDialog = false },
            onGoReflect = onNavigateToReflect
        )
    }

    focusTargetLever?.let { lever ->
        FocusTimerDialog(
            lever = lever,
            onDismiss = { focusTargetLever = null },
            onCompleteLever = { viewModel.completeLeverFromFocus(lever) }
        )
    }

    if (showEditGameDialog && game != null) {
        EditLifeGameDialog(
            game = game!!,
            onDismiss = { showEditGameDialog = false },
            onSave = { updated ->
                viewModel.updateLifeGame(updated)
                showEditGameDialog = false
            }
        )
    }

    brokenConstraintTarget?.let { rule ->
        AlertDialog(
            onDismissRequest = { brokenConstraintTarget = null },
            containerColor = PaperColors.PaperCard,
            title = { Text("破戒觉察：目的论诊断") },
            text = {
                Column {
                    Text(
                        text = "规则：$rule\n\n一切行为皆有目的。这次破戒，你此刻在逃避什么不适感，或在保护哪一个旧身份？",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = defenseNote,
                        onValueChange = { defenseNote = it },
                        placeholder = { Text("简短写下你的真实动机...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.recordConstraintStatus(rule, kept = false, reflection = defenseNote)
                        if (defenseNote.isNotBlank()) {
                            viewModel.addAutopilotLog(
                                question = "破戒归因：$rule",
                                response = defenseNote,
                                directionScore = -1,
                                isIdentityDefense = true
                            )
                        }
                        defenseNote = ""
                        brokenConstraintTarget = null
                    }
                ) {
                    Text("记录并校准", color = PaperColors.Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { brokenConstraintTarget = null }) {
                    Text("取消")
                }
            }
        )
    }

    procrastinationTarget?.let { lever ->
        AlertDialog(
            onDismissRequest = { procrastinationTarget = null },
            containerColor = PaperColors.PaperCard,
            title = { Text("拖延目的论归因") },
            text = {
                Column {
                    Text(
                        text = "昨日未完成：${lever.title}\n\n阿德勒认为：拖延往往是为了逃避评判、维持安全感或保护旧身份。这件事背后，你在回避什么？",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = defenseNote,
                        onValueChange = { defenseNote = it },
                        placeholder = { Text("写下最诚实的答案...") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (defenseNote.isNotBlank()) {
                            viewModel.addAutopilotLog(
                                question = "拖延归因：${lever.title}",
                                response = defenseNote,
                                directionScore = -1,
                                isIdentityDefense = true
                            )
                        }
                        viewModel.deleteLever(lever.id)
                        defenseNote = ""
                        procrastinationTarget = null
                    }
                ) {
                    Text("记录并放下", color = PaperColors.Terracotta)
                }
            },
            dismissButton = {
                TextButton(onClick = { procrastinationTarget = null }) {
                    Text("取消")
                }
            }
        )
    }
}

@Composable
private fun EditLifeGameDialog(
    game: LifeGameEntity,
    onDismiss: () -> Unit,
    onSave: (LifeGameEntity) -> Unit
) {
    var antiVision by remember(game) { mutableStateOf(game.antiVision) }
    var vision by remember(game) { mutableStateOf(game.vision) }
    var declarations by remember(game) { mutableStateOf(game.identityDeclarations) }
    var oneYear by remember(game) { mutableStateOf(game.oneYearGoal) }
    var oneMonth by remember(game) { mutableStateOf(game.oneMonthProject) }
    var constraints by remember(game) { mutableStateOf(game.constraintsText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperColors.PaperCard,
        title = { Text("编辑人生游戏副本") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = antiVision,
                    onValueChange = { antiVision = it },
                    label = { Text("一句话反愿景") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vision,
                    onValueChange = { vision = it },
                    label = { Text("一句话愿景（正在成为什么样的人）") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = declarations,
                    onValueChange = { declarations = it },
                    label = { Text("新身份宣言（每行一条）") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = oneYear,
                    onValueChange = { oneYear = it },
                    label = { Text("1 年核心目标") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = oneMonth,
                    onValueChange = { oneMonth = it },
                    label = { Text("本月重点攻坚项目") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = constraints,
                    onValueChange = { constraints = it },
                    label = { Text("约束规则（每行一条）") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        game.copy(
                            antiVision = antiVision.trim(),
                            vision = vision.trim(),
                            identityDeclarations = declarations.trim(),
                            oneYearGoal = oneYear.trim(),
                            oneMonthProject = oneMonth.trim(),
                            constraintsText = constraints.trim()
                        )
                    )
                }
            ) {
                Text("保存修改", color = PaperColors.ForestSage)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
