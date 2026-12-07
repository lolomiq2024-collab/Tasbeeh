package com.yawmi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.DhikrItem
import com.yawmi.app.data.tr

/** شاشة إضافة ذكر جديد أو تعديل ذكر موجود ([initial] غير فارغ). */
@Composable
fun AddDhikrScreen(
    padding: PaddingValues,
    initial: DhikrItem?,
    onSave: (DhikrItem) -> Unit,
    onDelete: (() -> Unit)?,
    onBack: () -> Unit
) {
    val base = remember { initial ?: DhikrItem(id = System.currentTimeMillis(), title = "") }
    val presets = listOf(0, 33, 50, 100)

    var title by remember { mutableStateOf(base.title) }
    var quranic by remember { mutableStateOf(base.quranic) }
    var totalText by remember { mutableStateOf(if (base.total == 0) "" else base.total.toString()) }
    var goal by remember { mutableIntStateOf(base.goal) }
    var goalCustom by remember { mutableStateOf(if (base.goal in presets) "" else base.goal.toString()) }
    var daily by remember { mutableIntStateOf(base.dailyGoal) }
    var dailyCustom by remember { mutableStateOf(if (base.dailyGoal in presets) "" else base.dailyGoal.toString()) }
    var onGoal by remember { mutableIntStateOf(base.onGoal) }
    var onDaily by remember { mutableIntStateOf(base.onDaily) }
    var vibPress by remember { mutableIntStateOf(base.vibPress) }
    var vibGoal by remember { mutableIntStateOf(base.vibGoal) }
    var vibDaily by remember { mutableIntStateOf(base.vibDaily) }
    var sound by remember { mutableStateOf(base.sound) }
    var showTotal by remember { mutableStateOf(base.showTotal) }
    var showDaily by remember { mutableStateOf(base.showDaily) }
    var showRounds by remember { mutableStateOf(base.showRounds) }

    val moveLabels = listOf(tr("انتقال مباشر"), tr("اسأل أولاً"), tr("لا تنتقل"))
    val vibLabels = listOf(tr("بدون"), tr("ضعيف"), tr("متوسط"), tr("قوي"))
    val cleanTitle = title.trim()

    Column(Modifier.fillMaxSize()) {
        SubHeader(tr(if (initial == null) "إضافة ذِكر جديد" else "تعديل الذِكر"), onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppField(title, { title = it }, tr("عنوان الذِكر"))
            CheckRow(tr("نص قرآني"), quranic) { quranic = it }
            AppField(
                totalText, { totalText = it.filter { c -> c.isDigit() }.take(9) },
                tr("العدد الإجمالي"), keyboard = KeyboardType.Number
            )

            GoalPicker(
                tr("الهدف"), goal, goalCustom,
                onPick = { goal = it; goalCustom = "" },
                onCustom = { goalCustom = it; goal = it.toIntOrNull() ?: 0 }
            )
            GoalPicker(
                tr("الهدف اليومي"), daily, dailyCustom,
                onPick = { daily = it; dailyCustom = "" },
                onCustom = { dailyCustom = it; daily = it.toIntOrNull() ?: 0 }
            )

            FieldTitle(tr("الانتقال للذِكر التالي عند بلوغ الهدف في كل مرة"))
            Segmented(moveLabels, onGoal, { onGoal = it })
            FieldTitle(tr("الانتقال للذِكر التالي عند بلوغ الهدف اليومي"))
            Segmented(moveLabels, onDaily, { onDaily = it })

            FieldTitle(tr("الاهتزاز (عند الضغط)"))
            Segmented(vibLabels, vibPress, { vibPress = it })
            FieldTitle(tr("الاهتزاز (الهدف)"))
            Segmented(vibLabels, vibGoal, { vibGoal = it })
            FieldTitle(tr("الاهتزاز (الهدف اليومي)"))
            Segmented(vibLabels, vibDaily, { vibDaily = it })

            CheckRow(tr("التنبيه الصوتي"), sound) { sound = it }
            CheckRow(tr("إظهار العدد الإجمالي"), showTotal) { showTotal = it }
            CheckRow(tr("إظهار المجموع اليومي"), showDaily) { showDaily = it }
            CheckRow(tr("إظهار عدد مرات الإكمال"), showRounds) { showRounds = it }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldButton(
                    tr("حفظ"), Modifier.weight(1f), enabled = cleanTitle.isNotEmpty()
                ) {
                    onSave(
                        base.copy(
                            title = cleanTitle,
                            quranic = quranic,
                            total = totalText.toIntOrNull() ?: 0,
                            goal = goal,
                            dailyGoal = daily,
                            onGoal = onGoal,
                            onDaily = onDaily,
                            vibPress = vibPress,
                            vibGoal = vibGoal,
                            vibDaily = vibDaily,
                            sound = sound,
                            showTotal = showTotal,
                            showDaily = showDaily,
                            showRounds = showRounds
                        )
                    )
                }
                GlassBox(Modifier.weight(1f), radius = 22.dp, alpha = 0.2f, onClick = onBack) {
                    Text(
                        tr("إلغاء"), color = Color.White, fontFamily = UiFont, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
            if (onDelete != null) {
                GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.12f, onClick = onDelete) {
                    Text(
                        tr("حذف"), color = Color(0xFFFFB4AB), fontFamily = UiFont, fontWeight = FontWeight.Bold,
                        fontSize = 16.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    )
                }
            }
        }
    }
}

/** اختيار هدف: ∞ (بدون هدف) أو 33 أو 50 أو 100، أو رقم مخصّص. */
@Composable
private fun GoalPicker(
    title: String,
    goal: Int,
    custom: String,
    onPick: (Int) -> Unit,
    onCustom: (String) -> Unit
) {
    val presets = listOf(0, 33, 50, 100)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldTitle(title)
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Segmented(
                listOf("∞", "33", "50", "100"),
                if (custom.isEmpty()) presets.indexOf(goal) else -1,
                { onPick(presets[it]) },
                Modifier.weight(1.6f)
            )
            AppField(
                custom, { onCustom(it.filter { c -> c.isDigit() }.take(6)) },
                tr("تحديد"), Modifier.weight(1f), KeyboardType.Number
            )
        }
    }
}
