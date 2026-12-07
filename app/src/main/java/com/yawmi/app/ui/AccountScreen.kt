package com.yawmi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.Account
import com.yawmi.app.data.tr

@Composable
fun AccountScreen(padding: PaddingValues, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var mode by remember { mutableIntStateOf(0) }
    var kind by remember { mutableIntStateOf(0) }
    var id by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val me = Account.current

    Column(Modifier.fillMaxSize()) {
        SubHeader(tr("الحساب"), onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = padding.calculateBottomPadding() + 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (me != null) {
                GlassBox(Modifier.fillMaxWidth(), radius = 22.dp, alpha = 0.14f) {
                    Column(Modifier.fillMaxWidth().padding(18.dp)) {
                        Text(
                            tr("مسجّل الدخول"), color = Color.White.copy(alpha = 0.7f),
                            fontFamily = UiFont, fontSize = 14.sp
                        )
                        Text(
                            me, color = GoldSoft, fontFamily = UiFont, fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                }
                GoldButton(tr("تسجيل الخروج"), Modifier.fillMaxWidth()) {
                    Account.logout(ctx)
                }
            } else {
                Segmented(
                    listOf(tr("تسجيل الدخول"), tr("حساب جديد")), mode,
                    { mode = it; error = null }
                )
                Segmented(
                    listOf(tr("البريد الإلكتروني"), tr("رقم الهاتف")), kind,
                    { kind = it; id = ""; error = null }
                )
                AppField(
                    id, { id = it; error = null },
                    tr(if (kind == 0) "البريد الإلكتروني" else "رقم الهاتف"),
                    keyboard = if (kind == 0) KeyboardType.Email else KeyboardType.Phone
                )
                AppField(pass, { pass = it; error = null }, tr("كلمة المرور"), password = true)
                if (mode == 1) {
                    AppField(pass2, { pass2 = it; error = null }, tr("تأكيد كلمة المرور"), password = true)
                }
                val err = error
                if (err != null) {
                    Text(
                        tr(err), color = Color(0xFFFFB4AB), fontFamily = UiFont, fontSize = 14.sp
                    )
                }
                GoldButton(
                    tr(if (mode == 0) "دخول" else "إنشاء الحساب"), Modifier.fillMaxWidth()
                ) {
                    val result = if (mode == 0) {
                        Account.login(ctx, kind, id, pass)
                    } else {
                        Account.register(ctx, kind, id, pass, pass2)
                    }
                    error = result
                    if (result == null) {
                        id = ""
                        pass = ""
                        pass2 = ""
                    }
                }
            }
        }
    }
}
