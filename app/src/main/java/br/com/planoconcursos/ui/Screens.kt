package br.com.planoconcursos.ui

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.planoconcursos.R
import br.com.planoconcursos.*
import br.com.planoconcursos.R
import br.com.planoconcursos.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@Composable
private fun Btn(text: String, enabled: Boolean = true, sound: () -> Unit = Sounds::click, onClick: () -> Unit) =
    Button({ sound(); onClick() }, Modifier.fillMaxWidth().heightIn(min = 52.dp), enabled) { Text(text) }

@Composable
private fun Tile(text: String, onClick: () -> Unit) =
    Card(Modifier.fillMaxWidth().clickable { Sounds.click(); onClick() }) { Text(text, Modifier.padding(16.dp)) }

@Composable
private fun Confirm(text: String, onNo: () -> Unit, onYes: () -> Unit) = AlertDialog(
    onDismissRequest = onNo,
    text = { Text(text) },
    confirmButton = { TextButton({ Sounds.click(); onYes() }) { Text(stringResource(R.string.yes)) } },
    dismissButton = { TextButton({ Sounds.click(); onNo() }) { Text(stringResource(R.string.no)) } },
)

@Composable
private fun modeLabel(mode: String) = stringResource(if (mode == "TRUE_FALSE") R.string.tf else R.string.mc)

@Composable
private fun date(ms: Long): String {
    val locale = LocalContext.current.resources.configuration.locales[0]
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.MEDIUM, locale).format(Date(ms))
}

private fun score(f: List<String>, i: Int) =
    Score(f[i * 2].toIntOrNull() ?: 0, f[i * 2 + 1].toIntOrNull() ?: 0)

@Composable
fun App(vm: AppViewModel, reportRequest: Boolean, onReportShown: () -> Unit, onLanguage: (String) -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val sessions by vm.sessions.collectAsState()
    var screen by rememberSaveable { mutableStateOf("home") }
    var name by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf("") }
    var start by rememberSaveable { mutableLongStateOf(0L) }
    var end by rememberSaveable { mutableLongStateOf(0L) }
    var detail by rememberSaveable { mutableLongStateOf(0L) }
    val busy = screen == "running" || screen == "form"

    BackHandler(screen != "home") { if (!busy) screen = "home" }
    LaunchedEffect(reportRequest) {
        if (reportRequest) {
            if (!busy) screen = "report"
            onReportShown()
        }
    }

    // Explicação antes de pedir a permissão (Android 13+)
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    var explain by rememberSaveable { mutableStateOf(ctx.needsPermission() && ctx.prefsNow()[ASKED] != true) }
    if (explain) Confirm(
        stringResource(R.string.notif_explain),
        { explain = false; ctx.savePref(ASKED, true) },
    ) {
        explain = false
        ctx.savePref(ASKED, true)
        ask.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        val onBar = MaterialTheme.colorScheme.onPrimary
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.app_name), Modifier.weight(1f).padding(vertical = 8.dp),
                color = onBar, style = MaterialTheme.typography.titleLarge,
            )
            if (screen == "home") IconButton({ Sounds.click(); screen = "settings" }) {
                Icon(Icons.Default.Settings, stringResource(R.string.settings), tint = onBar)
            } else if (!busy) TextButton({ Sounds.click(); screen = "home" }) {
                Text(stringResource(R.string.back), color = onBar)
            }
        }
        key(screen) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val title = MaterialTheme.typography.titleMedium
                when (screen) {
                    "home" -> {
                        Btn(stringResource(R.string.start_timer)) { name = ""; mode = ""; screen = "setup" }
                        val recent = sessions.count { it.endMillis >= System.currentTimeMillis() - FIVE_DAYS_MS }
                        Tile(stringResource(R.string.recent, recent)) { screen = "report" }
                        if (sessions.isEmpty()) Text(stringResource(R.string.empty))
                        sessions.forEach { s ->
                            Tile("${s.examName}\n${modeLabel(s.mode)} | ${date(s.startMillis)} | ${formatDuration(s.durationSec)}") {
                                detail = s.id; screen = "detail"
                            }
                        }
                    }
                    "setup" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("MULTIPLE", "TRUE_FALSE").forEach { m ->
                                val label = modeLabel(m)
                                val pick = { Sounds.click(); mode = m }
                                if (mode == m) Button(pick, Modifier.weight(1f)) { Text(label) }
                                else OutlinedButton(pick, Modifier.weight(1f)) { Text(label) }
                            }
                        }
                        OutlinedTextField(
                            name, { name = it.take(60) }, Modifier.fillMaxWidth(),
                            label = { Text(stringResource(R.string.exam_name)) }, singleLine = true,
                        )
                        Btn(stringResource(R.string.begin), mode.isNotEmpty() && name.isNotBlank(), Sounds::start) {
                            start = System.currentTimeMillis(); screen = "running"
                        }
                    }
                    "running" -> {
                        var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
                        LaunchedEffect(Unit) {
                            while (true) { now = System.currentTimeMillis(); delay(200) }
                        }
                        Text("$name | ${modeLabel(mode)}", style = title)
                        Text(formatDuration((now - start) / 1000), fontSize = 56.sp)
                        Btn(stringResource(R.string.finish), sound = Sounds::finish) {
                            end = System.currentTimeMillis(); screen = "form"
                        }
                    }
                    "form" -> {
                        var f by rememberSaveable { mutableStateOf(List(6) { "" }) }
                        var discard by rememberSaveable { mutableStateOf(false) }
                        var saving by remember { mutableStateOf(false) }
                        listOf(R.string.spec, R.string.math, R.string.port).forEachIndexed { i, topic ->
                            val need = stringResource(if (i == 0) R.string.required else R.string.optional)
                            Text("${stringResource(topic)} ($need)", style = title)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(R.string.hits, R.string.misses).forEachIndexed { j, label ->
                                    val k = i * 2 + j
                                    OutlinedTextField(
                                        f[k],
                                        { v -> f = f.toMutableList().also { it[k] = v.filter(Char::isDigit).take(4) } },
                                        Modifier.weight(1f),
                                        label = { Text(stringResource(label)) }, singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    )
                                }
                            }
                            Text("${stringResource(R.string.total)}: ${score(f, i).total}")
                        }
                        val ready = f[0].isNotEmpty() && f[1].isNotEmpty() && !saving
                        Btn(stringResource(R.string.save), ready, Sounds::finish) {
                            saving = true
                            val session = Session(
                                0, name.trim(), mode, start, end, (end - start) / 1000,
                                score(f, 0), score(f, 1), score(f, 2),
                            )
                            vm.save(session) { detail = it; screen = "detail" }
                        }
                        TextButton({ Sounds.click(); discard = true }) { Text(stringResource(R.string.discard)) }
                        if (discard) Confirm(stringResource(R.string.confirm_discard), { discard = false }) { screen = "home" }
                    }
                    "detail" -> sessions.find { it.id == detail }?.also { s ->
                        var del by rememberSaveable { mutableStateOf(false) }
                        val topics = listOf(s.specific, s.math, s.portuguese)
                        Text(s.examName, style = MaterialTheme.typography.headlineSmall)
                        Text(modeLabel(s.mode))
                        Text(stringResource(R.string.time, formatDuration(s.durationSec)))
                        Text(stringResource(R.string.start_at, date(s.startMillis)))
                        Text(stringResource(R.string.end_at, date(s.endMillis)))
                        if (s.mode == "TRUE_FALSE") Text(
                            stringResource(R.string.net, topics.sumOf { it.hits - it.misses }),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Charts(topics.map { it.hits.toFloat() to it.misses.toFloat() })
                        TextButton({ Sounds.click(); del = true }) {
                            Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                        }
                        if (del) Confirm(stringResource(R.string.confirm_delete), { del = false }) {
                            vm.delete(s.id); screen = "home"
                        }
                    }
                    "report" -> {
                        val r = buildReport(sessions.filter { it.endMillis >= System.currentTimeMillis() - FIVE_DAYS_MS })
                        Text(stringResource(R.string.report), style = MaterialTheme.typography.headlineSmall)
                        Text(stringResource(R.string.sessions_n, r.sessions))
                        Text(stringResource(R.string.total_q, r.questions))
                        if (r.sessions == 0) Text(stringResource(R.string.encourage))
                        Text(stringResource(R.string.averages), style = title)
                        Charts(listOf(r.specific, r.math, r.portuguese).map { it.hits.toFloat() to it.misses.toFloat() })
                    }
                    "settings" -> {
                        Text(stringResource(R.string.language), style = title)
                        val lang = remember { ctx.prefsNow()[LANG] ?: "pt-BR" }
                        listOf("pt-BR" to "Português (Brasil)", "en" to "English", "es" to "Español").forEach { (tag, label) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { Sounds.click(); onLanguage(tag) },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(tag == lang, null)
                                Text(label, Modifier.padding(12.dp))
                            }
                        }
                        var vol by remember { mutableFloatStateOf(Sounds.volume) }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton({
                                vol = if (vol == 0f) 0.7f else 0f
                                Sounds.volume = vol
                                ctx.savePref(VOLUME, vol)
                            }) { Text(if (vol == 0f) "🔇" else "🔊", fontSize = 24.sp) }
                            Text(stringResource(R.string.volume, (vol * 100).toInt()))
                        }
                        Slider(
                            vol, { vol = it; Sounds.volume = it },
                            onValueChangeFinished = { ctx.savePref(VOLUME, vol) },
                        )
                        Btn(stringResource(R.string.test_sound), sound = Sounds::start) {}
                        Btn(stringResource(R.string.test_notif)) {
                            if (ctx.needsPermission()) ask.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else scope.launch { notifyReport(ctx) }
                        }
                    }
                    else -> {}
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
