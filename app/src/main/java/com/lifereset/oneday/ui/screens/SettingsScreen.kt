package com.lifereset.oneday.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.lifereset.oneday.notifications.NotificationHelper
import com.lifereset.oneday.ui.LifeResetViewModel
import com.lifereset.oneday.ui.components.PaperCard
import com.lifereset.oneday.ui.theme.PaperColors
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun SettingsScreen(
    viewModel: LifeResetViewModel,
    onStartNewReset: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val scope = rememberCoroutineScope()

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    val versionName = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
        }.getOrDefault("1.0.0")
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val md = viewModel.buildMarkdownExport()
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(md.toByteArray(Charsets.UTF_8))
                    }
                    true
                }.getOrDefault(false)
                exportStatus = if (ok) "Markdown 档案已成功导出！" else "导出失败，请重试。"
            }
        }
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
                text = "提醒与系统设置",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "防麻木随机调度 · 纯本地离线隐私存储",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            PaperCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("打断惯性状态提醒", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "开启后每日按设定频率与随机抖动触发觉察弹窗，帮你跳出无意识刷手机或拖延",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = settings.autopilotEnabled,
                        onCheckedChange = { viewModel.updateSettings(autopilotEnabled = it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PaperColors.ForestSage)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "每日觉察提醒次数：${settings.dailyPulseCount} 次/天",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = settings.dailyPulseCount.toFloat(),
                    onValueChange = { viewModel.updateSettings(dailyPulseCount = it.toInt()) },
                    valueRange = 1f..6f,
                    steps = 4,
                    colors = SliderDefaults.colors(
                        thumbColor = PaperColors.ForestSage,
                        activeTrackColor = PaperColors.ForestSage
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "防麻木随机抖动窗口：±${settings.jitterMinutes} 分钟",
                    style = MaterialTheme.typography.titleMedium
                )
                Slider(
                    value = settings.jitterMinutes.toFloat(),
                    onValueChange = { viewModel.updateSettings(jitterMinutes = it.toInt()) },
                    valueRange = 0f..30f,
                    steps = 5,
                    colors = SliderDefaults.colors(
                        thumbColor = PaperColors.OchreGold,
                        activeTrackColor = PaperColors.OchreGold
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(
                            "每晚复盘提醒时间：%02d:%02d",
                            settings.eveningHour,
                            settings.eveningMinute
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                val nextHour = (settings.eveningHour + 23) % 24
                                viewModel.updateSettings(eveningHour = nextHour)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) { Text("-1h", maxLines = 1, softWrap = false) }
                        OutlinedButton(
                            onClick = {
                                val nextHour = (settings.eveningHour + 1) % 24
                                viewModel.updateSettings(eveningHour = nextHour)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) { Text("+1h", maxLines = 1, softWrap = false) }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { NotificationHelper.showAutopilotNotification(context, 0) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("立即发送一条测试觉察通知")
                }
            }
        }

        // 二期：隐私应用锁与 Markdown 导出
        item {
            PaperCard {
                Text("隐私保护与数据导出", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("隐私应用锁（4 位 PIN 码）", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (settings.appLockEnabled) "已开启（离开前台超过 5 分钟自动重新锁定）" else "保护你的深度自我剖析与私密觉察",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(
                        checked = settings.appLockEnabled,
                        onCheckedChange = { checked ->
                            if (checked && !settings.hasAppLockPin) {
                                pinInput = ""
                                pinError = null
                                showPinDialog = true
                            } else {
                                viewModel.setAppLock(enabled = checked)
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = PaperColors.ForestSage)
                    )
                }

                if (settings.hasAppLockPin) {
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            pinInput = ""
                            pinError = null
                            showPinDialog = true
                        },
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("修改 4 位 PIN 密码", color = PaperColors.OchreGold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        exportStatus = null
                        exportLauncher.launch("life-reset-archive-${LocalDate.now()}.md")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("一键导出全部档案为 Markdown (.md)", color = PaperColors.ForestSage)
                }
                if (exportStatus != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = exportStatus!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperColors.ForestSage
                    )
                }
            }
        }

        item {
            PaperCard(containerColor = PaperColors.ParchmentSurface) {
                Text("新周期重启", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "当你进入停滞期或到达季度/年度节点，随时可以发起新一轮重启日梳理，重新校准你的行动面板。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        viewModel.startNewResetSession()
                        onStartNewReset()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                ) {
                    Text("开启新一轮重启日")
                }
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
                        Text("关于「醒日」", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "醒日 · 一日重启人生  v$versionName",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TextButton(onClick = { showPrivacyDialog = true }) {
                        Text("隐私声明", color = PaperColors.ForestSage)
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = PaperColors.PaperCard,
            title = { Text("隐私声明 · 纯本地离线存储") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. 零网络数据收集：本应用不申请网络权限，不会收集、上传或共享你的任何个人记录、照片或使用行为。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "2. 纯本地存储：你的重启日协议、觉察记录、复盘档案和手写照片均仅保存在你自己的手机本地存储空间中，且已禁用系统云自动备份。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "3. 权限最小化说明：\n• 通知权限：仅用于在本地按你设定的频率发送觉察与复盘提醒。\n• 相机功能：仅在你主动点击拍照图标保存手写纸张时调用系统相机。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "4. 数据自主权：你可以随时通过「一键导出 Markdown」备份全部记录，或在系统设置中彻底清除应用数据。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("我知道了", color = PaperColors.ForestSage)
                }
            }
        )
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = PaperColors.PaperCard,
            title = { Text("设置 4 位数字密码") },
            text = {
                Column {
                    Text(
                        text = "请输入 4 位纯数字 PIN 码。开启后下次启动应用需验证此密码。",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { value ->
                            if (value.length <= 4 && value.all { it.isDigit() }) {
                                pinInput = value
                                pinError = null
                            }
                        },
                        placeholder = { Text("例如：1234") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (pinError != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = pinError!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.Terracotta
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (pinInput.length != 4) {
                            pinError = "请输入完整的 4 位数字"
                        } else {
                            viewModel.setAppLock(enabled = true, pin = pinInput)
                            showPinDialog = false
                        }
                    }
                ) {
                    Text("保存并开启", color = PaperColors.ForestSage)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
