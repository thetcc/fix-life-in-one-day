package com.lifereset.oneday.data.model

enum class ResetPhase(val label: String) {
    NOT_STARTED("尚未开启"),
    MORNING("早晨 · 心理挖掘"),
    DAYTIME("白天 · 打断惯性"),
    EVENING("晚上 · 搭建规则"),
    COMPLETED("已完成 · 运行中")
}

enum class CalibrationType(val label: String) {
    DAILY_EVENING("每晚复盘"),
    DAY_7_AUDIT("7天审计"),
    MONTHLY_BOSS("月末总结"),
    QUARTERLY_RESET("季度深度重启")
}
