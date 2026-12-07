package com.example.ecovision

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun EcoPageHeader(title: String, p: EcoPalette, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Atpakaļ", tint = p.text) }
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = p.text)
    }
}

@Composable
private fun EcoSwitchRow(title: String, description: String, checked: Boolean, p: EcoPalette, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = p.text, fontWeight = FontWeight.SemiBold)
            Text(description, color = p.muted, fontSize = 12.sp)
        }
        Switch(checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun EcoSection(title: String, p: EcoPalette, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, color = p.text, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Column(Modifier.fillMaxWidth().background(p.panel, RoundedCornerShape(24.dp)).padding(18.dp), content = content)
    }
}

@Composable
fun SettingsScreen(
    p: EcoPalette,
    prefs: EcoPreferences,
    theme: String,
    onThemeChange: (String) -> Unit,
    onBack: () -> Unit,
    onDeveloper: () -> Unit
) {
    var stabilize by remember { mutableStateOf(prefs.stabilize) }
    var animations by remember { mutableStateOf(prefs.animations) }
    var unlocked by remember { mutableStateOf(prefs.developerUnlocked) }
    var shareFrames by remember { mutableStateOf(prefs.shareFrames) }
    var showConsent by remember { mutableStateOf(false) }
    var deleteStatus by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(p.background).statusBarsPadding()
        .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)) {
        EcoPageHeader("Iestatījumi", p, onBack)
        EcoSection("Izskats", p) {
            Text("Tēma", color = p.text, fontWeight = FontWeight.SemiBold)
            listOf("system" to "Kā sistēmā", "light" to "Gaišā", "dark" to "Tumšā").forEach { (value, title) ->
                Row(Modifier.fillMaxWidth().clickable { onThemeChange(value) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = theme == value, onClick = { onThemeChange(value) })
                    Text(title, color = p.text)
                }
            }
            HorizontalDivider(color = p.soft)
            EcoSwitchRow("Plūdenas animācijas", "Saskarnes un rezultātu animācijas", animations, p) {
                animations = it; prefs.animations = it
            }
        }
        EcoSection("Kamera un skenēšana", p) {
            EcoSwitchRow("Stabils rezultāts", "Samazina lēcienus starp kategorijām", stabilize, p) {
                stabilize = it; prefs.stabilize = it
            }
            Text(if (shareFrames) "Prognoze notiek ierīcē. Fiksētie kadri tiek nosūtīti pārbaudei."
                else "Prognoze notiek pilnībā ierīcē. Kadri netiek saglabāti.", color = p.muted, fontSize = 12.sp)
        }
        EcoSection("Palīdzi uzlabot EcoVision", p) {
            EcoSwitchRow("Kopīgot fiksētos kadrus",
                "Sūtīt fiksētos kadrus un tavus labojumus komandai, lai pārbaudītu un uzlabotu modeli",
                shareFrames, p) {
                if (it) showConsent = true
                else { shareFrames = false; prefs.shareFrames = false; prefs.shareConsentAsked = true }
            }
            HorizontalDivider(color = p.soft)
            Row(Modifier.fillMaxWidth().clickable(enabled = !deleting) {
                deleting = true
                deleteStatus = "Dzēšam…"
                scope.launch {
                    val n = FeedbackUploader.deleteAll(prefs.deviceId)
                    deleteStatus = when (n) {
                        null -> "Neizdevās izdzēst. Pārbaudi savienojumu un mēģini vēlreiz"
                        0 -> "Kopīgoti kadri nav atrasti"
                        else -> "Izdzēsti kopīgotie kadri: $n"
                    }
                    deleting = false
                }
            }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Dzēst manus kopīgotos kadrus", color = p.text, fontWeight = FontWeight.SemiBold)
                    Text(deleteStatus ?: "Izdzēš visus no šīs ierīces nosūtītos kadrus", color = p.muted, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = p.text)
            }
        }
        if (unlocked) {
            EcoSection("Papildus", p) {
                Row(Modifier.fillMaxWidth().clickable(onClick = onDeveloper).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Izstrādātājiem", color = p.text, fontWeight = FontWeight.SemiBold)
                        Text("Procenti un prognožu atkļūdošana", color = p.muted, fontSize = 12.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = p.text)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
    if (showConsent) ShareConsentDialog(
        onAllow = { shareFrames = true; prefs.shareFrames = true; prefs.shareConsentAsked = true; showConsent = false },
        onDeny = { shareFrames = false; prefs.shareFrames = false; prefs.shareConsentAsked = true; showConsent = false }
    )
}

@Composable
fun DeveloperScreen(p: EcoPalette, prefs: EcoPreferences, onBack: () -> Unit) {
    var showPercent by remember { mutableStateOf(prefs.showPercent) }
    var showRaw by remember { mutableStateOf(prefs.showRaw) }
    var custom by remember { mutableStateOf(prefs.customThresholds) }
    var high by remember { mutableFloatStateOf(prefs.highThreshold) }
    var low by remember { mutableFloatStateOf(prefs.lowThreshold) }
    Column(Modifier.fillMaxSize().background(p.background).statusBarsPadding()
        .verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        EcoPageHeader("Izstrādātāja režīms", p, onBack)
        EcoSection("Attēlošana", p) {
            EcoSwitchRow("Rādīt procentus", "Precīzs modeļa pārliecības novērtējums", showPercent, p) {
                showPercent = it; prefs.showPercent = it
            }
            HorizontalDivider(color = p.soft)
            EcoSwitchRow("Neapstrādātās prognozes", "Labākās prognozes sākotnējā vērtība", showRaw, p) {
                showRaw = it; prefs.showRaw = it
            }
        }
        EcoSection("Krāsu sliekšņi", p) {
            EcoSwitchRow("Savi sliekšņi", "Mainīt statusu robežas", custom, p) {
                custom = it; prefs.customThresholds = it
            }
            if (custom) {
                Text("Zaļš: no ${(high * 100).toInt()}%", color = p.text)
                // SharedPreferences rakstām, kad pirksts atlaists, nevis pie katra slīdņa soļa.
                Slider(value = high, onValueChange = { high = it.coerceAtLeast(low + 0.05f) },
                    onValueChangeFinished = { prefs.highThreshold = high }, valueRange = 0.55f..1.0f)
                Text("Dzeltens: no ${(low * 100).toInt()}%", color = p.text)
                Slider(value = low, onValueChange = { low = it.coerceAtMost(high - 0.05f) },
                    onValueChangeFinished = { prefs.lowThreshold = low }, valueRange = 0.05f..0.90f)
            } else Text("Standarts: zaļš no 80%, dzeltens no 50%.", color = p.muted, fontSize = 13.sp)
        }
        Text("Pārliecības skaitlis ir modeļa izvade, nevis pareizas klasifikācijas garantija.", color = p.muted, fontSize = 12.sp)
    }
}

@Composable
fun AboutScreen(p: EcoPalette, prefs: EcoPreferences, onBack: () -> Unit, onUnlock: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(p.background).statusBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)) {
        EcoPageHeader("Par lietotni", p, onBack)
        Column(Modifier.fillMaxWidth().background(p.panel, RoundedCornerShape(28.dp)).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("EcoVision", color = p.accent, fontSize = 35.sp, fontWeight = FontWeight.Black)
            Text("ŠĶIRO GUDRĀK", color = p.muted, letterSpacing = 3.sp)
            Text("Materiālu atpazīšana ar neironu tīklu tieši tavā ierīcē.", color = p.text)
            Text(if (prefs.shareFrames) "Fiksētie kadri tiek nosūtīti komandai pārbaudei (to var izslēgt iestatījumos)."
                else "Kamera analizē kadrus, nesaglabājot fotogrāfijas.", color = p.muted, fontSize = 13.sp)
            Text("'MusorDrop' veidotāji:\nVadošie inženieri: Valērijs Semjaņņikovs, Aleksandrs Babariks\nLīdzstrādnieks: ChatGPT", color = p.muted, fontSize = 13.sp)
            Text("Versija 1.2.1", color = p.text, modifier = Modifier.clickable {
                if (!prefs.developerUnlocked) {
                    taps++
                    if (taps >= 7) { prefs.developerUnlocked = true; onUnlock() }
                }
            }.padding(12.dp))
            if (prefs.developerUnlocked) Text("Izstrādātāja režīms atvērts iestatījumos", color = p.accent, fontSize = 12.sp)
            else if (taps >= 3) Text("Līdz izstrādātāja režīmam: ${7 - taps}", color = p.muted, fontSize = 12.sp)
        }
    }
}