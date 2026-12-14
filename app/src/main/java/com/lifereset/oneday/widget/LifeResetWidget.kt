package com.lifereset.oneday.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.lifereset.oneday.MainActivity
import com.lifereset.oneday.data.local.DailyLeverEntity
import com.lifereset.oneday.data.local.DatabaseProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

class LifeResetWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val dao = DatabaseProvider.getDatabase(context).dao()
        val game = dao.getLifeGame()
        val levers = dao.getLeversForDate(LocalDate.now().toString()).take(3)

        provideContent {
            WidgetContent(
                antiVision = game?.antiVision?.ifBlank { "尚未设定反愿景，点击开启人生重启日" }
                    ?: "尚未开启行动面板，点击进入「醒日」",
                level = game?.level ?: 1,
                bossProgress = game?.oneMonthProgressPercent ?: 0,
                levers = levers
            )
        }
    }

    companion object {
        val LEVER_ID_KEY = ActionParameters.Key<Long>("lever_id")

        fun requestUpdate(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    LifeResetWidget().updateAll(context)
                }
            }
        }
    }
}

@Composable
private fun WidgetContent(
    antiVision: String,
    level: Int,
    bossProgress: Int,
    levers: List<DailyLeverEntity>
) {
    val bgPaper = ColorProvider(Color(0xFFFAF6F0))
    val inkCharcoal = ColorProvider(Color(0xFF2C2825))
    val terracotta = ColorProvider(Color(0xFFB85042))
    val sageGreen = ColorProvider(Color(0xFF3B6E52))
    val ochreGold = ColorProvider(Color(0xFFC48334))
    val sepia = ColorProvider(Color(0xFF6E655E))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgPaper)
            .padding(14.dp)
            .clickable(actionStartActivity<MainActivity>())
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = "反愿景 · 绝不退回",
                style = TextStyle(
                    color = terracotta,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = "Lv.$level · 本月攻坚 $bossProgress%",
                style = TextStyle(
                    color = ochreGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = antiVision,
            maxLines = 2,
            style = TextStyle(
                color = inkCharcoal,
                fontSize = 13.sp
            )
        )

        Spacer(modifier = GlanceModifier.height(10.dp))

        Text(
            text = "今日关键小事 (${levers.count { it.isCompleted }}/${levers.size})",
            style = TextStyle(
                color = sageGreen,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(modifier = GlanceModifier.height(4.dp))

        if (levers.isEmpty()) {
            Text(
                text = "点击添加今日 2–3 件关键行动",
                style = TextStyle(color = sepia, fontSize = 12.sp)
            )
        } else {
            levers.forEach { lever ->
                val mark = if (lever.isCompleted) "☑" else "☐"
                Row(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable(
                            actionRunCallback<ToggleLeverAction>(
                                actionParametersOf(LifeResetWidget.LEVER_ID_KEY to lever.id)
                            )
                        )
                ) {
                    Text(
                        text = "$mark  ${lever.title}",
                        maxLines = 1,
                        style = TextStyle(
                            color = if (lever.isCompleted) sepia else inkCharcoal,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }
    }
}

class ToggleLeverAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val leverId = parameters[LifeResetWidget.LEVER_ID_KEY] ?: return
        val dao = DatabaseProvider.getDatabase(context).dao()
        val today = LocalDate.now().toString()
        val target = dao.getLeversForDate(today).find { it.id == leverId } ?: return

        val nextDone = !target.isCompleted
        dao.updateLever(target.copy(isCompleted = nextDone))

        val game = dao.getLifeGame()
        if (game != null) {
            val delta = if (nextDone) target.xpReward else -target.xpReward
            val nextXp = (game.xp + delta).coerceAtLeast(0)
            dao.upsertLifeGame(
                game.copy(xp = nextXp, level = nextXp / 100 + 1, updatedAt = System.currentTimeMillis())
            )
        }
        LifeResetWidget().update(context, glanceId)
    }
}
