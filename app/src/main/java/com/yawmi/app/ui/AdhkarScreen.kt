package com.yawmi.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yawmi.app.data.ar

/** [count] = عدد التكرار؛ صفر يعني نصًا بلا عدّاد. */
private data class AdhkarItem(val text: String, val count: Int = 0)

private const val SAYYID =
    "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ"
private const val BISMILLAH =
    "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ"
private const val RADITU =
    "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا"
private const val TAHLEEL =
    "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ"
private const val AFIYA = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ"

private val adhkarTabs: List<Pair<String, List<AdhkarItem>>> = listOf(
    "الصباح" to listOf(
        AdhkarItem("أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، $TAHLEEL", 1),
        AdhkarItem("اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ", 1),
        AdhkarItem(SAYYID, 1),
        AdhkarItem(BISMILLAH, 3),
        AdhkarItem(RADITU, 3),
        AdhkarItem("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 100),
        AdhkarItem("أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", 100),
        AdhkarItem(AFIYA, 1)
    ),
    "المساء" to listOf(
        AdhkarItem("أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، $TAHLEEL", 1),
        AdhkarItem("اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ", 1),
        AdhkarItem(SAYYID, 1),
        AdhkarItem(BISMILLAH, 3),
        AdhkarItem(RADITU, 3),
        AdhkarItem("سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", 100),
        AdhkarItem("أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", 100),
        AdhkarItem(AFIYA, 1)
    ),
    "بعد الصلاة" to listOf(
        AdhkarItem("أَسْتَغْفِرُ اللَّهَ", 3),
        AdhkarItem("اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ", 1),
        AdhkarItem("سُبْحَانَ اللَّهِ", 33),
        AdhkarItem("الْحَمْدُ لِلَّهِ", 33),
        AdhkarItem("اللَّهُ أَكْبَرُ", 33),
        AdhkarItem(TAHLEEL, 1)
    )
)

private val duasTabs: List<Pair<String, List<AdhkarItem>>> = listOf(
    "أدعية قرآنية" to listOf(
        AdhkarItem("رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ"),
        AdhkarItem("رَبِّ اشْرَحْ لِي صَدْرِي * وَيَسِّرْ لِي أَمْرِي"),
        AdhkarItem("رَبِّ زِدْنِي عِلْمًا"),
        AdhkarItem("رَبَّنَا ظَلَمْنَا أَنفُسَنَا وَإِن لَّمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ"),
        AdhkarItem("لَّا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ"),
        AdhkarItem("رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا"),
        AdhkarItem("رَّبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِي صَغِيرًا"),
        AdhkarItem("رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِن لَّدُنكَ رَحْمَةً إِنَّكَ أَنتَ الْوَهَّابُ")
    ),
    "أدعية نبوية" to listOf(
        AdhkarItem("يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ"),
        AdhkarItem("اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى"),
        AdhkarItem(AFIYA),
        AdhkarItem("حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ"),
        AdhkarItem("اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ"),
        AdhkarItem("اللَّهُمَّ اغْفِرْ لِي ذَنْبِي، وَوَسِّعْ لِي فِي دَارِي، وَبَارِكْ لِي فِي رِزْقِي")
    )
)

@Composable
fun AdhkarScreen(padding: PaddingValues, onBack: () -> Unit) {
    DhikrList("الأذكار", adhkarTabs, padding, onBack)
}

@Composable
fun DuasScreen(padding: PaddingValues, onBack: () -> Unit) {
    DhikrList("الأدعية", duasTabs, padding, onBack)
}

@Composable
private fun DhikrList(
    title: String,
    tabs: List<Pair<String, List<AdhkarItem>>>,
    padding: PaddingValues,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val taps = remember { mutableStateMapOf<String, Int>() }
    Column(Modifier.fillMaxSize()) {
        SubHeader(title, onBack)
        Row(
            Modifier.padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { k, t ->
                GlassBox(radius = 20.dp, alpha = if (k == tab) 0.34f else 0.10f, onClick = { tab = k }) {
                    Text(
                        t.first, color = if (k == tab) GoldSoft else Color.White,
                        fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            contentPadding = PaddingValues(
                start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(tabs[tab].second) { d ->
                val key = "$tab|${d.text}"
                val left = (d.count - (taps[key] ?: 0)).coerceAtLeast(0)
                val done = d.count > 0 && left == 0
                val click: (() -> Unit)? =
                    if (d.count > 0 && !done) ({ taps[key] = (taps[key] ?: 0) + 1 }) else null
                GlassBox(
                    Modifier.fillMaxWidth(), radius = 22.dp,
                    alpha = if (done) 0.30f else 0.14f, onClick = click
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            d.text, color = if (done) GoldSoft else Color.White,
                            fontFamily = QuranFont, fontWeight = FontWeight.Bold,
                            fontSize = 22.sp, lineHeight = 38.sp, textAlign = TextAlign.Center
                        )
                        if (d.count > 0) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (done) "تم" else "${left.ar()} / ${d.count.ar()}",
                                color = Gold, fontFamily = UiFont, fontWeight = FontWeight.Bold, fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
