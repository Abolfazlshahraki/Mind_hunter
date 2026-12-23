package com.mindhunter.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090A0D)
private val Panel = Color(0xFF17191F)
private val Red = Color(0xFFE53935)
private val Muted = Color(0xFF9A9DA7)
private val White = Color(0xFFF4F4F5)

data class Game(val id: Int, val title: String, val subtitle: String, val unlocked: Boolean)
data class Puzzle(val title: String, val story: String, val answer: String, val explanation: String, val hint: String)

private val games = listOf(
    Game(1, "پرونده‌های جنایی", "ردیابی حقیقت در میان مدارک", true),
    Game(2, "سایه‌های ناشناس", "تشخیص حقیقت از شکل‌های مبهم", false),
    Game(3, "زبان‌های ممنوعه", "رمزگشایی پیام‌های ناشناخته", false),
    Game(4, "ذهن‌های تاریک", "حل تناقض‌ها و استنتاج منطقی", false)
)

private val samplePuzzles = listOf(
    Puzzle(
        "پرونده ۰۰۱؛ ساعت خاموش",
        "مردی در اتاقی بسته پیدا شده است. ساعت دیواری روی ۸:۲۰ ایستاده. پنجره باز است و باران به داخل اتاق می‌بارد. روی میز یک شمع خاموش و یک لیوان آب دیده می‌شود. کارآگاه می‌فهمد ساعت به‌خاطر قطع برق ایستاده، نه زمان حادثه. کدام مدرک برای تعیین زمان واقعی حادثه کافی‌تر است؟",
        "دوربین راهرو",
        "ساعت متوقف‌شده و وضعیت شمع زمان دقیق را ثابت نمی‌کنند. ثبت پیوسته دوربین راهرو می‌تواند زمان ورود و خروج افراد را مشخص کند.",
        "به مدرکی فکر کن که زمان را مستقل از ساعت دیواری ثبت کرده باشد."
    ),
    Puzzle(
        "پرونده ۰۰۲؛ سه مظنون",
        "سه نفر می‌گویند: آرمان: «من آنجا نبودم.» بهرام: «آرمان دروغ می‌گوید.» کامران: «بهرام آنجا بود.» فقط یکی از این سه جمله درست است. چه نتیجه‌ای قطعی است؟",
        "کامران آنجا نبود",
        "اگر جمله آرمان درست باشد، جمله بهرام هم درست می‌شود و دو جمله درست خواهیم داشت؛ پس آرمان دروغ می‌گوید. با توجه به اینکه فقط یک جمله درست است، جمله بهرام باید درست و جمله کامران نادرست باشد؛ بنابراین کامران آنجا نبوده است.",
        "فرض کن جمله آرمان درست باشد؛ ببین چند جمله درست می‌شود."
    ),
    Puzzle(
        "پرونده ۰۰۳؛ اثر خیس",
        "در یک خانه، رد کفش خیس از در ورودی تا اتاق کار دیده می‌شود؛ اما هیچ ردپایی از اتاق به بیرون وجود ندارد. باران فقط بیرون خانه می‌بارد. کدام توضیح منطقی‌تر است؟",
        "فرد هنوز داخل خانه است",
        "ردپاها ورود را نشان می‌دهند و نبود مسیر خروج، با فرض خروج فرد سازگار نیست. محتمل‌ترین نتیجه این است که فرد هنوز داخل خانه است؛ البته برای قطعیت باید خانه بررسی شود.",
        "مسیر ردپاها را از ابتدا تا انتها دنبال کن."
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("mind_hunter", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Bg, surface = Panel, primary = Red,
                onBackground = White, onSurface = White
            )) {
                MindHunterApp(
                    savedStage = prefs.getInt("stage", 1),
                    onSaveStage = { prefs.edit().putInt("stage", it).apply() }
                )
            }
        }
    }
}

@Composable
fun MindHunterApp(savedStage: Int, onSaveStage: (Int) -> Unit) {
    var page by remember { mutableStateOf("home") }
    var selectedGame by remember { mutableIntStateOf(1) }
    var selectedStage by remember { mutableIntStateOf(savedStage) }
    var answer by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }

    val puzzle = samplePuzzles[(selectedStage - 1).coerceIn(0, samplePuzzles.lastIndex)]

    Surface(modifier = Modifier.fillMaxSize(), color = Bg) {
        CompositionLocalProvider(LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Rtl) {
            when (page) {
                "home" -> HomeScreen(
                    onStart = { page = "games" },
                    onContinue = { selectedGame = 1; page = "puzzle" },
                    onActivation = { page = "activation" }
                )
                "games" -> GamesScreen(
                    onBack = { page = "home" },
                    onChoose = { game ->
                        if (game.unlocked) { selectedGame = game.id; page = "stages" }
                        else page = "activation"
                    }
                )
                "stages" -> StagesScreen(
                    onBack = { page = "games" },
                    onChoose = { stage -> selectedStage = stage; answer = ""; message = ""; showHint = false; page = "puzzle" }
                )
                "puzzle" -> PuzzleScreen(
                    puzzle = puzzle,
                    stage = selectedStage,
                    answer = answer,
                    onAnswer = { answer = it },
                    message = message,
                    showHint = showHint,
                    score = score,
                    onHint = { showHint = true },
                    onCheck = {
                        if (normalize(answer) == normalize(puzzle.answer)) {
                            score += if (showHint) 70 else 100
                            message = "درست است! امتیاز این مرحله ثبت شد."
                            onSaveStage((selectedStage + 1).coerceAtMost(50))
                        } else message = "این پاسخ درست نیست؛ مدارک را دوباره بررسی کن."
                    },
                    onNext = {
                        selectedStage = (selectedStage + 1).coerceAtMost(50)
                        answer = ""; message = ""; showHint = false
                    },
                    onBack = { page = "stages" }
                )
                "activation" -> ActivationScreen(onBack = { page = "home" })
            }
        }
    }
}

private fun normalize(value: String): String =
    value.trim().lowercase()
        .replace("ي", "ی").replace("ك", "ک")
        .replace(Regex("\\s+"), "")

@Composable
fun ScreenFrame(title: String, onBack: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) Text("‹", color = Red, fontSize = 30.sp,
                    modifier = Modifier.clickable { onBack() }.padding(end = 12.dp))
                Text(title, color = White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            content()
        }
    )
}

@Composable
fun HomeScreen(onStart: () -> Unit, onContinue: () -> Unit, onActivation: () -> Unit) {
    ScreenFrame("MIND HUNTER") {
        Spacer(Modifier.height(35.dp))
        Text("MIND", color = White, fontSize = 42.sp, fontWeight = FontWeight.Black)
        Text("HUNTER", color = Red, fontSize = 42.sp, fontWeight = FontWeight.Black)
        Text("هر سرنخ، بخشی از حقیقت است.", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(30.dp))
        ActionButton("شروع تحقیقات", onStart)
        ActionButton("ادامه پرونده", onContinue, outlined = true)
        ActionButton("فعال‌سازی نسخه کامل", onActivation, outlined = true)
        Spacer(Modifier.weight(1f))
        Text("نسخه آفلاین • فصل اول", color = Muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
fun ActionButton(label: String, onClick: () -> Unit, outlined: Boolean = false) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (outlined) Panel else Red,
            contentColor = White
        )
    ) { Text(label, fontWeight = FontWeight.Bold) }
}

@Composable
fun GamesScreen(onBack: () -> Unit, onChoose: (Game) -> Unit) {
    ScreenFrame("انتخاب پرونده", onBack) {
        games.forEach { game ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onChoose(game) },
                colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(game.title, color = White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(game.subtitle, color = Muted, fontSize = 12.sp)
                    }
                    Text(if (game.unlocked) "ورود ←" else "🔒 قفل", color = if (game.unlocked) Red else Muted)
                }
            }
        }
        Text("برای دسترسی به هر چهار بازی، نسخه کامل را فعال کن.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun StagesScreen(onBack: () -> Unit, onChoose: (Int) -> Unit) {
    ScreenFrame("نقشه تحقیقات", onBack) {
        Text("پرونده‌های جنایی • ۵۰ مرحله", color = Muted)
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items((1..50).toList()) { stage ->
                Box(
                    Modifier.aspectRatio(1f).background(Panel, RoundedCornerShape(10.dp))
                        .clickable { onChoose(stage) },
                    contentAlignment = Alignment.Center
                ) { Text(stage.toString(), color = if (stage == 1) Red else White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun PuzzleScreen(
    puzzle: Puzzle, stage: Int, answer: String, onAnswer: (String) -> Unit,
    message: String, showHint: Boolean, score: Int,
    onHint: () -> Unit, onCheck: () -> Unit, onNext: () -> Unit, onBack: () -> Unit
) {
    ScreenFrame("پرونده شماره $stage", onBack) {
        Text(puzzle.title, color = Red, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(puzzle.story, color = White, fontSize = 15.sp, lineHeight = 25.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.padding(14.dp)) {
                Text("مدارک و سرنخ‌ها", color = Red, fontWeight = FontWeight.Bold)
                Text("• ساعت دیواری متوقف‌شده\n• پنجره باز و باران\n• آثار موجود در صحنه", color = Muted, lineHeight = 24.sp)
            }
        }
        Text("پاسخ خود را وارد کن:", color = White)
        BasicTextField(
            value = answer, onValueChange = onAnswer,
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(16.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = White, fontSize = 16.sp),
            decorationBox = { inner ->
                if (answer.isEmpty()) Text("پاسخ...", color = Muted)
                inner()
            }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onHint, colors = ButtonDefaults.buttonColors(containerColor = Panel)) { Text("راهنمایی", color = White) }
            Button(onClick = onCheck) { Text("بررسی پاسخ") }
        }
        if (showHint) Text("راهنمایی: ${puzzle.hint}", color = Color(0xFFFFC857))
        if (message.isNotBlank()) {
            Text(message, color = if (message.startsWith("درست")) Color(0xFF73D69A) else Red)
            if (message.startsWith("درست")) {
                Text("توضیح پاسخ: ${puzzle.explanation}", color = Muted, lineHeight = 22.sp)
                ActionButton("مرحله بعد", onNext)
            }
        }
        Text("امتیاز کل: $score", color = Muted)
    }
}

@Composable
fun ActivationScreen(onBack: () -> Unit) {
    var deviceCode by remember { mutableStateOf("شناسه دستگاه در نسخه نهایی تولید می‌شود") }
    var license by remember { mutableStateOf("") }
    ScreenFrame("فعال‌سازی نسخه کامل", onBack) {
        Text("سه پرونده دیگر با دریافت مجوز سازنده باز می‌شوند.", color = Muted, lineHeight = 24.sp)
        Text("شناسه درخواست دستگاه", color = White, fontWeight = FontWeight.Bold)
        Text(deviceCode, color = Red, fontSize = 13.sp)
        Text("کد فعال‌سازی", color = White, fontWeight = FontWeight.Bold)
        BasicTextField(
            value = license, onValueChange = { license = it },
            modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(10.dp)).padding(16.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = White),
            decorationBox = { inner -> if (license.isEmpty()) Text("کد دریافتی از سازنده", color = Muted); inner() }
        )
        ActionButton("بررسی کد", { /* License verifier is added with issuer integration. */ })
        Text("این بخش در این نسخه نمایشی است؛ اعتبارسنجی رمزنگاری‌شده پس از اتصال ابزار صدور مجوز فعال می‌شود.", color = Muted, fontSize = 12.sp)
    }
}
