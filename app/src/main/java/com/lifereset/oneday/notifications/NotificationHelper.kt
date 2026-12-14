package com.lifereset.oneday.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.lifereset.oneday.MainActivity
import com.lifereset.oneday.R

object NotificationHelper {
    const val CHANNEL_AUTOPILOT = "autopilot_interrupt"
    const val CHANNEL_CALIBRATION = "evening_calibration"
    const val CHANNEL_AUDIT = "periodic_audit"

    const val EXTRA_TARGET_ROUTE = "target_route"
    const val EXTRA_PROMPT_QUESTION = "prompt_question"
    const val EXTRA_REFLECT_SECTION = "reflect_section"

    val autopilotPrompts = listOf(
        "此刻做这件事，你是在逃避什么？",
        "如果有人录像过去 2 小时，会推断你真正想要什么？",
        "你正在走向讨厌的生活，还是声称想要的生活？",
        "有哪件“最重要的事”，你正假装它不重要？",
        "今天做的哪些事是在“为旧习惯找借口”，而非服务未来？",
        "今天什么时候感觉最有生命力？什么时候最麻木？",
        "你在用“活着”交换“安全感”吗？这笔交易值得吗？"
    )

    fun createChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val autopilotChannel = NotificationChannel(
            CHANNEL_AUTOPILOT,
            "打断惯性状态提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "白天定时/随机弹出觉察提问，打断无意识惯性"
        }

        val calibrationChannel = NotificationChannel(
            CHANNEL_CALIBRATION,
            "每晚复盘与纠偏",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "每晚复盘今日关键小事、约束边界与鲜活度"
        }

        val auditChannel = NotificationChannel(
            CHANNEL_AUDIT,
            "周期性复盘与审计",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "第 7 天变化审计与月末项目总结提醒"
        }

        manager.createNotificationChannels(
            listOf(autopilotChannel, calibrationChannel, auditChannel)
        )
    }

    fun showAutopilotNotification(context: Context, slotIndex: Int) {
        val prompt = autopilotPrompts[slotIndex % autopilotPrompts.size]
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, "reflect")
            putExtra(EXTRA_PROMPT_QUESTION, prompt)
            putExtra(EXTRA_REFLECT_SECTION, 0)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            1000 + slotIndex,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AUTOPILOT)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("暂停 60 秒 · 打断惯性状态")
            .setContentText(prompt)
            .setStyle(NotificationCompat.BigTextStyle().bigText(prompt))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(2000 + slotIndex, notification)
    }

    fun showEveningCalibrationNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, "reflect")
            putExtra(EXTRA_REFLECT_SECTION, 1)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            3001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_CALIBRATION)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("每晚 3 分钟复盘")
            .setContentText("花 3 分钟结算今日关键小事与守约情况，定好明天方向。")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(3001, notification)
    }

    fun showDay7AuditNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, "reflect")
            putExtra(EXTRA_REFLECT_SECTION, 1)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            4001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AUDIT)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("第 7 天身份审计")
            .setContentText("距离你开启重启已经过去 7 天：你是否真正变成了新的人？")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(4001, notification)
    }

    fun showMonthlyBossNotification(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_TARGET_ROUTE, "reflect")
            putExtra(EXTRA_REFLECT_SECTION, 1)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            4002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_AUDIT)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("月度 Boss 战结算")
            .setContentText("本月即将结束：复盘你的 1 个月项目，收获 XP 与成果，校准下月方向。")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(4002, notification)
    }
}
