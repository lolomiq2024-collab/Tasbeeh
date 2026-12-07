package com.yawmi.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun FieldTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, color = Color.White, fontFamily = UiFont, fontWeight = FontWeight.Bold,
        fontSize = 15.sp, modifier = modifier
    )
}

/** شريط خيارات متجاور (مثل ضعيف / متوسط / قوي). [selected] = -1 يعني لا شيء محدد. */
@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.25f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) Gold else Color.Transparent)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelect(i) }
                    .padding(vertical = 10.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label, color = if (on) Emerald900 else Color.White,
                    fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun CheckRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    GlassBox(Modifier.fillMaxWidth(), radius = 18.dp, alpha = 0.12f, onClick = { onChange(!checked) }) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title, color = Color.White, fontFamily = UiFont, fontWeight = FontWeight.Bold,
                fontSize = 16.sp, modifier = Modifier.weight(1f)
            )
            Checkbox(
                checked = checked, onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = Gold, checkmarkColor = Emerald900,
                    uncheckedColor = Color.White.copy(alpha = 0.7f)
                )
            )
        }
    }
}

@Composable
fun AppField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
    password: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        singleLine = true,
        label = { Text(label, fontFamily = UiFont) },
        textStyle = TextStyle(color = Color.White, fontFamily = UiFont, fontSize = 16.sp),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboard),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Gold,
            unfocusedBorderColor = Color.White.copy(alpha = 0.35f),
            focusedLabelColor = Gold,
            unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
            cursorColor = Gold
        ),
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun GoldButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(listOf(GoldSoft, Gold, Color(0xFFB8913A))),
                alpha = if (enabled) 1f else 0.4f
            )
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, color = Emerald900, fontFamily = UiFont, fontWeight = FontWeight.Bold,
            fontSize = 16.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        )
    }
}
