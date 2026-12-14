package com.lifereset.oneday.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.lifereset.oneday.ui.theme.PaperColors

@Composable
fun OnboardingOverlay(
    onFinish: (goProtocol: Boolean) -> Unit,
    onRequestNotification: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = PaperColors.IvoryBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "醒日 · 一日重启人生 (${page + 1}/3)",
                    style = MaterialTheme.typography.labelMedium,
                    color = PaperColors.ForestSage
                )
                TextButton(onClick = { onFinish(false) }) {
                    Text("跳过", color = PaperColors.InkSepia)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (page) {
                    0 -> {
                        Text(
                            text = "改变失败，往往不是不够自律",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "多数时候，我们只是在“惯性麻木”里重复昨天的自己——没真正看清不想活成的样子，也没给自己定下清晰的新规则。",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        PaperCard(containerColor = PaperColors.TerracottaSoft.copy(alpha = 0.55f)) {
                            Text(
                                text = "「醒日 · 一日重启人生」不是一份装满 20 件事的待办清单，而是一套帮你重塑日常方向的轻量操作系统。",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    1 -> {
                        Text(
                            text = "只需记住 3 步使用节奏",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif
                        )
                        PaperCard(containerColor = PaperColors.ParchmentSurface) {
                            Text("第 1 天 · 在「协议」定规则", style = MaterialTheme.typography.titleMedium, color = PaperColors.ForestSage)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "花一天时间梳理痛苦、反愿景与目标，一键生成你的个人行动面板。",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        PaperCard(containerColor = PaperColors.ParchmentSurface) {
                            Text("第 2 天起 · 每天用「今日」行动", style = MaterialTheme.typography.titleMedium, color = PaperColors.OchreGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "每天只聚焦 2–3 件真正推动改变的关键小事，守住自己的底线规则。",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        PaperCard(containerColor = PaperColors.ParchmentSurface) {
                            Text("随时 / 每晚 · 在「觉察」防跑偏", style = MaterialTheme.typography.titleMedium, color = PaperColors.Terracotta)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "白天收到提醒或走神时记 60 秒觉察；晚上花 2 分钟复盘，第 7 天与月末做阶段纠偏。",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = "允许提醒，在关键时刻拉你一把",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "白天随机弹出的轻提醒，能帮你跳出无意识刷手机或拖延；所有记录全部纯本地存储，保护你的隐私。",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        OutlinedButton(
                            onClick = onRequestNotification,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("检查 / 开启通知权限", color = PaperColors.ForestSage)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0..2).forEach { idx ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(if (page == idx) 10.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (page == idx) PaperColors.ForestSage else PaperColors.PaperBorder
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (page > 0) {
                        OutlinedButton(
                            onClick = { page -= 1 },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("上一步")
                        }
                    }
                    if (page < 2) {
                        Button(
                            onClick = { page += 1 },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                        ) {
                            Text("下一步")
                        }
                    } else {
                        Button(
                            onClick = { onFinish(true) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PaperColors.ForestSage)
                        ) {
                            Text("开启我的人生重启日")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UsageGuideDialog(
    onDismiss: () -> Unit,
    onReplayOnboarding: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperColors.PaperCard,
        title = {
            Column {
                Text("使用指南 · 「醒日」怎么用")
                Text(
                    text = "醒日 · 一日重启人生",
                    style = MaterialTheme.typography.labelMedium,
                    color = PaperColors.ForestSage
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. 「协议」Tab（只在第 1 天或想重启时用）",
                    style = MaterialTheme.typography.titleMedium,
                    color = PaperColors.ForestSage
                )
                Text(
                    text = "早晨分 3 步写清痛苦、反愿景与理想生活；白天通过提醒抓出惯性状态；晚上浓缩为 1 年目标、本月攻坚、2–3 件关键小事与底线规则，一键生成面板。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "2. 「今日」Tab（每天最常打开的行动面板）",
                    style = MaterialTheme.typography.titleMedium,
                    color = PaperColors.OchreGold
                )
                Text(
                    text = "每天看一眼顶部红绿提醒，专注完成 2–3 件关键小事（支持设为每日固定重复 & 开启专注倒计时），并打卡守住底线；想摆烂时可点「清醒 15 秒」急救。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "3. 「觉察」Tab（白天快记 + 周期复盘）",
                    style = MaterialTheme.typography.titleMedium,
                    color = PaperColors.Terracotta
                )
                Text(
                    text = "• 即时觉察：收到提醒或发现自己走神时，花 60 秒记录。\n• 周期复盘：每晚花 2 分钟给鲜活感打分，第 7 天与月末做阶段纠偏。\n• 手账档案：查看趋势图与全部历史记录。",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onReplayOnboarding()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("重新查看 3 页新手引导", color = PaperColors.ForestSage)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("知道了", color = PaperColors.ForestSage)
            }
        }
    )
}

@Composable
fun ProtocolExampleDialog(
    isMorning: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperColors.PaperCard,
        title = {
            Text(if (isMorning) "参考范例 · 早晨心理挖掘" else "参考范例 · 晚上制定规则")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isMorning) {
                    Text("场景示例：想摆脱内耗与拖延的上班族", style = MaterialTheme.typography.labelMedium, color = PaperColors.ForestSage)
                    Text("• 慢性不满：每天下班刷手机到凌晨 1 点，第二天精力极差，一直说想做副业却从未动手。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 5 年后普通周二（反愿景）：35 岁还在做毫无热情的重复工作，体检指标亮红灯，下班后依然靠短视频麻痹自己，觉得人生一眼望到头。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 放弃的旧人设：放弃“等我全部学完、状态完美了再开始”的拖延借口。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 3 年后理想周二：7 点自然醒，上午专注写代码/创作 2 小时，有稳定副业收入与健康体魄，晚上 11 点安心入睡。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 新身份宣言：我就是那种每天先完成核心输出再碰手机的人。", style = MaterialTheme.typography.bodyMedium)
                } else {
                    Text("场景示例：将思考浓缩成可执行规则", style = MaterialTheme.typography.labelMedium, color = PaperColors.ForestSage)
                    Text("• 一句话反愿景：绝不让 5 年后的自己还在讨厌的岗位上熬夜内耗、体态走样。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 一句话愿景：我正在成为精力充沛、每天稳定产出硬核作品的独立创作者。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 1 年核心目标：独立产品上线并跑通第一笔副业收入，体脂降到 18%。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 本月重点攻坚：30 天内完成 App 核心功能并发布首个内测版。", style = MaterialTheme.typography.bodyMedium)
                    Text("• 每日关键小事：\n  1) 早上先专注推进核心项目 60 分钟\n  2) 晚饭后快走或力量训练 30 分钟", style = MaterialTheme.typography.bodyMedium)
                    Text("• 日常底线规则：\n  - 上午 10 点前不刷短视频\n  - 23:30 前手机放客厅充电", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("看懂了，去填写", color = PaperColors.ForestSage)
            }
        }
    )
}
