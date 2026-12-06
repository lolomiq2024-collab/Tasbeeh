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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private class Story(val title: String, val refs: String, val body: String)

private val stories = listOf(
    Story(
        "آدم عليه السلام", "البقرة، الأعراف، طه",
        "أبو البشر، خلقه الله من طين ونفخ فيه من روحه، وأمر الملائكة بالسجود له فسجدوا إلا إبليس استكبارًا. " +
            "أسكنه الله وزوجه الجنة ونهاهما عن الأكل من شجرة معيّنة، فوسوس لهما الشيطان فأكلا منها، " +
            "ثم تابا فتاب الله عليهما وأنزلهما إلى الأرض.\n\nالعبرة: عداوة الشيطان للإنسان، وفضل التوبة والرجوع إلى الله."
    ),
    Story(
        "نوح عليه السلام", "هود، المؤمنون، العنكبوت، نوح",
        "دعا قومه إلى عبادة الله وحده نحو ألف سنة إلا خمسين عامًا، فلم يؤمن معه إلا قليل. " +
            "أمره الله بصنع السفينة فسخر منه قومه، ثم جاء الطوفان فنجّى الله نوحًا ومن آمن معه وأغرق المكذبين، " +
            "وكان من الغارقين ابنٌ لنوح لم يؤمن.\n\nالعبرة: الصبر على الدعوة، وأن النجاة بالإيمان لا بالنسب."
    ),
    Story(
        "هود عليه السلام", "الأعراف، هود، الأحقاف، الحاقة",
        "أُرسل إلى قوم عاد، وكانوا أشداء الأجسام يبنون الأبنية العالية. دعاهم إلى التوحيد وشكر نعمة الله " +
            "فاستكبروا واغتروا بقوتهم، فأرسل الله عليهم ريحًا شديدة باردة سخّرها عليهم سبع ليالٍ وثمانية أيام، " +
            "ونجّى هودًا ومن معه.\n\nالعبرة: القوة لا تغني عن الإيمان، والنعمة تستوجب الشكر."
    ),
    Story(
        "صالح عليه السلام", "الأعراف، هود، الشعراء، الشمس",
        "أُرسل إلى قوم ثمود، وكانوا ينحتون من الجبال بيوتًا. طلبوا آية، فأخرج الله لهم ناقة وجعل لها يومًا " +
            "تشرب فيه ولهم يوم، ونهاهم عن أن يمسّوها بسوء، فعقروها فأخذتهم الصيحة وأصبحوا في ديارهم هالكين.\n\n" +
            "العبرة: عاقبة الجحود بعد ظهور الآيات."
    ),
    Story(
        "إبراهيم عليه السلام", "البقرة، الأنبياء، الصافات، إبراهيم",
        "خليل الرحمن، دعا أباه وقومه إلى ترك عبادة الأصنام وحاجّهم، وكسّر أصنامهم فألقوه في النار، " +
            "فجعلها الله بردًا وسلامًا عليه. رُزق إسماعيل وإسحاق، وابتلاه الله بذبح ابنه فاستسلم هو وابنه لأمر الله، " +
            "ففداه الله بذبح عظيم. ورفع إبراهيم وإسماعيل قواعد البيت الحرام.\n\nالعبرة: التوحيد والتسليم لأمر الله."
    ),
    Story(
        "لوط عليه السلام", "الأعراف، هود، الحجر، الشعراء",
        "أُرسل إلى قومه فنهاهم عن فاحشة لم يسبقهم بها أحد من العالمين، فأصرّوا وكذّبوه وهدّدوه بالإخراج. " +
            "فأمره الله أن يسري بأهله ليلًا إلا امرأته، فجعل الله عالي القرية سافلها وأمطر عليها حجارة من سجّيل.\n\n" +
            "العبرة: عاقبة الإصرار على المعصية، وأن القرابة لا تنفع مع الكفر."
    ),
    Story(
        "يوسف عليه السلام", "سورة يوسف",
        "رأى في صغره أحد عشر كوكبًا والشمس والقمر ساجدين له، فحسده إخوته وألقوه في البئر، فالتقطته قافلة " +
            "وبيع في مصر. راودته امرأة العزيز فاستعصم فسُجن ظلمًا، وفسّر الرؤى، حتى مكّنه الله في الأرض " +
            "وجعله على خزائنها، ثم اجتمع بأبيه وإخوته وعفا عنهم.\n\nالعبرة: الصبر والعفة، وحسن العاقبة للمتقين."
    ),
    Story(
        "أيوب عليه السلام", "الأنبياء، ص",
        "ابتلاه الله في جسده وماله وأهله زمنًا طويلًا فصبر ولم يجزع، ثم دعا ربه أنه قد مسّه الضر وهو أرحم الراحمين، " +
            "فاستجاب الله له وكشف ما به وآتاه أهله ومثلهم معهم رحمة منه وذكرى للعابدين.\n\nالعبرة: الصبر عند البلاء."
    ),
    Story(
        "موسى عليه السلام", "القصص، طه، الأعراف، الشعراء",
        "وُلد في زمن فرعون الذي كان يذبّح أبناء بني إسرائيل، فألقته أمه في اليمّ بوحي من الله، فالتقطه آل فرعون " +
            "ونشأ في قصره. قتل رجلًا خطأً فخرج إلى مدين، وهناك تزوّج وعمل أجيرًا، ثم كلّمه الله عند الطور " +
            "وأرسله إلى فرعون بآيات منها العصا واليد. ولما خرج ببني إسرائيل أدركهم فرعون، فانفلق البحر " +
            "ونجا موسى ومن معه وغرق فرعون وجنوده.\n\nالعبرة: وعد الله حق، وعاقبة الظلم الهلاك."
    ),
    Story(
        "يونس عليه السلام", "يونس، الأنبياء، الصافات",
        "ذهب مغاضبًا قومه قبل أن يؤذن له، فركب السفينة، فاقترعوا فألقي في البحر فالتقمه الحوت. " +
            "فنادى في الظلمات منزّهًا الله ومعترفًا بخطئه، فنجّاه الله، ثم أرسله إلى مئة ألف أو يزيدون فآمنوا فمتّعهم الله.\n\n" +
            "العبرة: التسبيح والاستغفار سبب النجاة من الكرب."
    ),
    Story(
        "داود وسليمان عليهما السلام", "الأنبياء، النمل، سبأ، ص",
        "آتاهما الله علمًا وملكًا. ألان لداود الحديد وسخّر معه الجبال والطير تسبّح، وعلّمه صنعة الدروع. " +
            "وورث سليمان داود، وعلّمه الله منطق الطير وسخّر له الريح والجن، وجرت في عهده قصة النملة والهدهد " +
            "وملكة سبأ التي أسلمت لله.\n\nالعبرة: شكر النعمة والتواضع مع القوة والملك."
    ),
    Story(
        "زكريا ويحيى عليهما السلام", "مريم، آل عمران، الأنبياء",
        "نادى زكريا ربه نداءً خفيًّا وقد ضعف عظمه واشتعل رأسه شيبًا وكانت امرأته عاقرًا، فبشّره الله بغلام اسمه يحيى، " +
            "لم يجعل له من قبلُ سميًّا، وآتاه الحكم صبيًّا وجعله بارًّا بوالديه.\n\nالعبرة: الدعاء، وأن الله لا يعجزه شيء."
    ),
    Story(
        "عيسى عليه السلام", "آل عمران، مريم، المائدة، النساء",
        "وُلد من مريم العذراء بكلمة من الله دون أب، وتكلّم في المهد، وأيّده الله بآيات بإذنه منها إبراء الأكمه " +
            "والأبرص وإحياء الموتى. دعا بني إسرائيل إلى عبادة الله وحده، واتبعه الحواريون، وأخبر القرآن أن الله رفعه إليه " +
            "وأنهم ما قتلوه وما صلبوه.\n\nالعبرة: قدرة الله المطلقة، وأن عيسى عبد الله ورسوله."
    )
)

@Composable
fun StoriesScreen(padding: PaddingValues, onBack: () -> Unit) {
    var open by remember { mutableIntStateOf(-1) }
    Column(Modifier.fillMaxSize()) {
        SubHeader("قصص الأنبياء", onBack)
        LazyColumn(
            contentPadding = PaddingValues(
                start = 18.dp, end = 18.dp, bottom = padding.calculateBottomPadding() + 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(stories) { i, s ->
                val on = open == i
                GlassBox(
                    Modifier.fillMaxWidth(), radius = 22.dp, alpha = if (on) 0.2f else 0.12f,
                    onClick = { open = if (on) -1 else i }
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NumberBadge(i + 1)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                s.title, color = if (on) GoldSoft else Color.White,
                                fontFamily = QuranFont, fontWeight = FontWeight.Bold, fontSize = 22.sp
                            )
                        }
                        if (on) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                s.body, color = Color.White, fontFamily = UiFont,
                                fontSize = 15.sp, lineHeight = 27.sp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "وردت في: ${s.refs}", color = Gold, fontFamily = UiFont, fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    "ملخصات موجزة مستندة إلى ما ورد في القرآن الكريم؛ للتفصيل راجع القرآن وكتب التفسير.",
                    color = Color.White.copy(0.55f), fontFamily = UiFont, fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}
