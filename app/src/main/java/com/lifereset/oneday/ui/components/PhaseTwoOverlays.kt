package com.lifereset.oneday.ui.components

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lifereset.oneday.data.local.DailyLeverEntity
import com.lifereset.oneday.ui.theme.PaperColors
import kotlinx.coroutines.delay

@Composable
fun AntiVisionSosDialog(
    antiVision: String,
    identityDeclarations: String,
    onDismiss: () -> Unit,
    onGoReflect: () -> Unit
) {
    var remainingSeconds by remember { mutableIntStateOf(15) }

    LaunchedEffect(Unit) {
        while (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val breathHint = when {
        remainingSeconds == 0 -> "15 秒已到，你已经重新拿回主导权"
        remainingSeconds % 6 >= 3 -> "慢慢吸气…… 看清你绝不想退回的人生"
        else -> "缓缓呼气…… 放下此刻的冲动"
    }

    Dialog(
        onDismissRequest = { if (remainingSeconds == 0) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = PaperColors.IvoryBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 36.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "冲动急救 · 清醒 15 秒",
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperColors.Terracotta
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (remainingSeconds > 0) "${remainingSeconds}s" else "已清醒",
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (remainingSeconds > 0) PaperColors.Terracotta else PaperColors.ForestSage
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = breathHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaperColors.InkSepia,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PaperCard(
                        containerColor = PaperColors.TerracottaSoft,
                        borderColor = PaperColors.Terracotta.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "绝不想活成的样子（反愿景）",
                            style = MaterialTheme.typography.labelMedium,
                            color = PaperColors.Terracotta
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = antiVision.ifBlank { "尚未填写反愿景，请在「协议」或编辑规则中补充。" },
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif
                        )
                    }

                    if (identityDeclarations.isNotBlank()) {
                        PaperCard(
                            containerColor = PaperColors.ForestSageSoft,
                            borderColor = PaperColors.ForestSage.copy(alpha = 0.4f)
                        ) {
                            Text(
                                text = "你正在成为谁（新身份宣言）",
                                style = MaterialTheme.typography.labelMedium,
                                color = PaperColors.ForestSage
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = identityDeclarations,
                                style = MaterialTheme.typography.bodyLarge,
                                color = PaperColors.ForestSage
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = remainingSeconds == 0,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                    ) {
                        Text(
                            if (remainingSeconds > 0) "请先静心呼吸 (${remainingSeconds}s)" else "我已清醒，回到当下"
                        )
                    }
                    TextButton(
                        onClick = {
                            onDismiss()
                            onGoReflect()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("顺手记一笔 60 秒觉察", color = PaperColors.InkSepia)
                    }
                }
            }
        }
    }
}

@Composable
fun FocusTimerDialog(
    lever: DailyLeverEntity,
    onDismiss: () -> Unit,
    onCompleteLever: () -> Unit
) {
    val presets = listOf(25, 45, 60)
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember(selectedMinutes) { mutableIntStateOf(selectedMinutes * 60) }
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(running, selectedMinutes) {
        while (running && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
        if (running && remainingSeconds == 0) {
            running = false
            finished = true
            onCompleteLever()
        }
    }

    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = 1f - (remainingSeconds.toFloat() / totalSeconds.toFloat())
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperColors.PaperCard,
        title = {
            Column {
                Text("专注执行 · 深度推进", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = lever.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaperColors.ForestSage
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { m ->
                        val active = selectedMinutes == m
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) PaperColors.ForestSage else PaperColors.ParchmentSurface
                                )
                                .clickable(enabled = !running) {
                                    selectedMinutes = m
                                    finished = false
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${m} 分钟",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) PaperColors.PaperCard else PaperColors.InkCharcoal
                            )
                        }
                    }
                }

                Text(
                    text = String.format("%02d:%02d", mins, secs),
                    style = MaterialTheme.typography.headlineMedium,
                    color = PaperColors.ForestSage
                )

                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PaperColors.ForestSage,
                    trackColor = PaperColors.ParchmentSurface
                )

                if (finished) {
                    Text(
                        text = "专注完成！已自动打卡并奖励 +${lever.xpReward} XP。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaperColors.ForestSage
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { running = !running },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                    ) {
                        Text(if (running) "暂停" else "开始专注")
                    }
                    OutlinedButton(
                        onClick = {
                            running = false
                            remainingSeconds = selectedMinutes * 60
                            finished = false
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("重置", maxLines = 1, softWrap = false)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (!finished) {
                        onCompleteLever()
                    }
                    onDismiss()
                }
            ) {
                Text(
                    text = if (finished) "完成" else "提前完成并打卡",
                    color = PaperColors.ForestSage
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}

@Suppress("DEPRECATION")
@Composable
fun PinLockOverlay(
    onVerifyPin: (String) -> Boolean,
    onUnlocked: () -> Unit,
    onResetAppLock: () -> Unit
) {
    val context = LocalContext.current
    val keyguardManager = remember(context) {
        context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
    }

    var input by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var pendingResetAfterAuth by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }

    val deviceAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            if (pendingResetAfterAuth) {
                pendingResetAfterAuth = false
                onResetAppLock()
            } else {
                onUnlocked()
            }
        } else {
            pendingResetAfterAuth = false
            errorMsg = "系统安全验证未通过，请重试"
        }
    }

    fun launchSystemAuth(resetPinOnSuccess: Boolean) {
        val km = keyguardManager
        if (km == null || !km.isDeviceSecure) {
            errorMsg = "当前手机未设置系统锁屏密码，请先在系统「设置 → 安全」中开启锁屏密码或指纹"
            return
        }
        val title = if (resetPinOnSuccess) "验证身份以重置「醒日」PIN 码" else "解锁「醒日」隐私保护锁"
        val desc = if (resetPinOnSuccess) {
            "验证通过后将清除旧 PIN 码并解锁，不会丢失任何记录"
        } else {
            "请使用手机指纹、面容或锁屏密码验证"
        }
        val intent = km.createConfirmDeviceCredentialIntent(title, desc)
        if (intent != null) {
            pendingResetAfterAuth = resetPinOnSuccess
            errorMsg = null
            deviceAuthLauncher.launch(intent)
        } else {
            errorMsg = "无法调用系统安全验证，请检查手机锁屏设置"
        }
    }

    fun appendDigit(d: String) {
        if (input.length >= 4) return
        val next = input + d
        input = next
        errorMsg = null
        if (next.length == 4) {
            if (onVerifyPin(next)) {
                onUnlocked()
            } else {
                errorMsg = "密码不正确，请重试"
                input = ""
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PaperColors.IvoryBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "醒日 · 隐私保护锁",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Serif
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "请输入 4 位数字密码以查看你的个人档案",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaperColors.InkSepia
                )
                Spacer(modifier = Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    (0..3).forEach { idx ->
                        val filled = idx < input.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) PaperColors.ForestSage else PaperColors.PaperBorder
                                )
                        )
                    }
                }
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = PaperColors.Terracotta,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("清空", "0", "删除")
                )
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PaperColors.PaperCard)
                                    .clickable {
                                        when (key) {
                                            "清空" -> {
                                                input = ""
                                                errorMsg = null
                                            }
                                            "删除" -> {
                                                if (input.isNotEmpty()) {
                                                    input = input.dropLast(1)
                                                }
                                            }
                                            else -> appendDigit(key)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PaperColors.InkCharcoal
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { launchSystemAuth(resetPinOnSuccess = false) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("用手机指纹 / 锁屏密码解锁", color = PaperColors.ForestSage)
                }
                TextButton(
                    onClick = { showForgotDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("忘记 PIN 密码？通过手机锁屏验证重置", color = PaperColors.InkSepia)
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            containerColor = PaperColors.PaperCard,
            title = { Text("忘记 PIN 密码？") },
            text = {
                Text(
                    text = "点击下方按钮并通过手机指纹、面容或系统锁屏密码验证后，将自动清除旧 PIN 码并为你解锁进入。你的所有重启记录和觉察手账都会完整保留，后续可在「设置」中重新设定密码。",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showForgotDialog = false
                        launchSystemAuth(resetPinOnSuccess = true)
                    }
                ) {
                    Text("验证手机锁屏并重置", color = PaperColors.ForestSage)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
