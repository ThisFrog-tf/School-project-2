package com.focusforge.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FocusForgeApp() }
    }
}

data class TaskItem(val title: String, val done: Boolean = false)

@Composable
fun FocusForgeApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("focusforge", 0) }
    var english by remember { mutableStateOf(prefs.getBoolean("english", false)) }
    var darkMode by remember { mutableStateOf(prefs.getBoolean("darkMode", true)) }
    val bg = if (darkMode) Color(0xFF080808) else Color(0xFFF5F5F5)
    val panel = if (darkMode) Color(0xFF171717) else Color(0xFFFFFFFF)
    val accent = if (darkMode) Color(0xFFFFFFFF) else Color(0xFF000000)
    val primaryText = if (darkMode) Color.White else Color(0xFF111111)
    val muted = if (darkMode) Color(0xFFAAAAAA) else Color(0xFF666666)
    var taskText by remember { mutableStateOf("") }
    var tasks by remember { mutableStateOf(loadTasks(prefs.getString("tasks", null))) }
    var seconds by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(0) }

    fun save() {
        prefs.edit().putBoolean("english", english).putString("tasks", JSONArray().apply {
            tasks.forEach { put(JSONObject().put("title", it.title).put("done", it.done)) }
        }.toString()).apply()
    }

    LaunchedEffect(running) {
        while (running && seconds > 0) {
            delay(1000)
            seconds--
        }
        if (seconds == 0) running = false
    }

    val t: (String, String) -> String = { ru, en -> if (english) en else ru }
    MaterialTheme(colorScheme = if (darkMode) darkColorScheme(primary = accent, background = bg, surface = panel) else lightColorScheme(primary = accent, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().background(bg).padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("FocusForge", color = primaryText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text(t("Планируй. Действуй. Расти.", "Plan. Focus. Grow."), color = muted, fontSize = 13.sp)
                }
                Text(if (english) "RU" else "EN", color = accent, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(panel, RoundedCornerShape(12.dp)).clickable {
                        english = !english; prefs.edit().putBoolean("english", english).apply()
                    }.padding(horizontal = 16.dp, vertical = 10.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (darkMode) "☼" else "☾", color = accent, fontWeight = FontWeight.Bold,
                    modifier = Modifier.background(panel, RoundedCornerShape(12.dp)).clickable {
                        darkMode = !darkMode; prefs.edit().putBoolean("darkMode", darkMode).apply()
                    }.padding(horizontal = 14.dp, vertical = 10.dp))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
                listOf(t("План", "Plan"), t("Фокус", "Focus"), t("Тренировка", "Workout")).forEachIndexed { i, label ->
                    val active = selected == i
                    Text(label, color = if (active) (if (darkMode) Color.Black else Color.White) else muted, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f).background(if (active) accent else panel, RoundedCornerShape(14.dp))
                            .clickable { selected = i }.padding(vertical = 12.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            when (selected) {
                0 -> {
                    Text(t("Твой день", "Your day"), color = primaryText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(t("Маленькие шаги каждый день.", "Small steps every day."), color = muted, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
                    Image(painterResource(R.drawable.meme_1), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(118.dp).clip(RoundedCornerShape(16.dp)).padding(bottom = 10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = taskText, onValueChange = { taskText = it }, modifier = Modifier.weight(1f),
                            placeholder = { Text(t("Новая задача", "New task"), color = muted) }, singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = primaryText, unfocusedTextColor = primaryText))
                        Spacer(Modifier.width(8.dp))
                        Button(onClick = { if (taskText.isNotBlank()) { tasks = tasks + TaskItem(taskText.trim()); taskText = ""; save() } }, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("+", color = if (darkMode) Color.Black else Color.White, fontSize = 20.sp) }
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(tasks) { index, item ->
                            Row(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(14.dp)).clickable {
                                tasks = tasks.toMutableList().also { it[index] = item.copy(done = !item.done) }; save()
                            }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = item.done, onCheckedChange = { checked -> tasks = tasks.toMutableList().also { it[index] = item.copy(done = checked) }; save() })
                                Text(item.title, color = if (item.done) muted else primaryText, modifier = Modifier.weight(1f))
                                if (item.done) Text("✓", color = accent)
                            }
                        }
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(t("Совет: добавь учёбу, отдых и движение.", "Tip: add study, rest and movement."), color = muted, fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            Image(painterResource(R.drawable.meme_5), contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                        }
                    }
                }
                1 -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(top = 24.dp)) {
                    Text(t("Время фокуса", "Focus time"), color = primaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(t("Убери отвлечения и начни.", "Remove distractions and begin."), color = muted, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(40.dp))
                    Text(String.format("%02d:%02d", seconds / 60, seconds % 60), color = accent, fontSize = 58.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { running = !running }, colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text(if (running) t("Пауза", "Pause") else t("Старт", "Start"), color = if (darkMode) Color.Black else Color.White) }
                        OutlinedButton(onClick = { running = false; seconds = 25 * 60 }) { Text(t("Сброс", "Reset"), color = primaryText) }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(t("25 минут фокуса • 5 минут отдыха", "25 min focus • 5 min break"), color = muted, fontSize = 12.sp)
                    Spacer(Modifier.height(22.dp))
                    Image(painterResource(R.drawable.meme_2), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                }
                else -> Column {
                    Text(t("Тренировка", "Workout"), color = primaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(t("Простой план активности", "A simple activity plan"), color = muted, modifier = Modifier.padding(top = 4.dp, bottom = 14.dp))
                    listOf(t("Разминка — 5 минут", "Warm-up — 5 min"), t("Приседания — 3 подхода", "Squats — 3 sets"), t("Отжимания — 3 подхода", "Push-ups — 3 sets"), t("Растяжка — 5 минут", "Stretching — 5 min")).forEach { line ->
                        Text("•  $line", color = primaryText, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).background(panel, RoundedCornerShape(12.dp)).padding(16.dp))
                    }
                    Text(t("Тренируйся в комфортном темпе.", "Train at a comfortable pace."), color = muted, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(14.dp))
                    Image(painterResource(R.drawable.meme_3), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                    Spacer(Modifier.height(10.dp))
                    Image(painterResource(R.drawable.meme_4), contentDescription = null, contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(16.dp)))
                }
            }
        }
    }
}

private fun loadTasks(raw: String?): List<TaskItem> {
    if (raw.isNullOrBlank()) return listOf(TaskItem("Учёба / Study"), TaskItem("Активность / Activity"))
    return try {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { val o = arr.getJSONObject(it); TaskItem(o.getString("title"), o.optBoolean("done")) }
    } catch (_: Exception) { emptyList() }
}
