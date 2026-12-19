package com.goulvant.camsync.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.goulvant.camsync.BuildConfig
import com.goulvant.camsync.R
import com.goulvant.camsync.data.AppSettings
import com.goulvant.camsync.data.CountdownStyle
import com.goulvant.camsync.ui.theme.BorderSubtle
import com.goulvant.camsync.ui.theme.SlateBg
import com.goulvant.camsync.ui.theme.SlateSurface
import com.goulvant.camsync.ui.theme.SlateSurfaceVariant
import com.goulvant.camsync.ui.theme.TextMuted
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onCountdownStyleChange: (CountdownStyle) -> Unit,
    onShowDataScreenChange: (Boolean) -> Unit,
    onShowSlateBeforeChange: (Boolean) -> Unit,
    onSlateBeforeSecondsChange: (Int) -> Unit,
    onShowSlateAfterChange: (Boolean) -> Unit,
    onSlateAfterSecondsChange: (Int) -> Unit,
    onUseCustomBrightnessChange: (Boolean) -> Unit,
    onClapBrightnessPercentChange: (Int) -> Unit,
    onVolumeKeyTriggerChange: (Boolean) -> Unit,
    onStartDelayChange: (Int) -> Unit,
    onBeepFrequencyChange: (Int) -> Unit,
    onTestBeep: (Int) -> Unit,
    onAudioOffsetChange: (Int) -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = SlateBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateBg,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                title = { Text("Paramètres", fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Countdown style
            SettingsSectionCard(title = "Style du compte à rebours (3 - 2 - 1)") {
                CountdownStyle.entries.forEach { style ->
                    val selected = settings.countdownStyle == style
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCountdownStyleChange(style) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onCountdownStyleChange(style) }
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (style == CountdownStyle.IMAX_3D) "${style.label} (défaut)" else style.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = style.description,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // 2. Ardoise Info (Before & After clap)
            SettingsSectionCard(title = "Ardoise Info") {
                Text(
                    text = "Affiche les informations de la vidéo en plein écran avant et/ou après la séquence de clap.",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))

                SlateDurationOptionRow(
                    label = "Avant le clap",
                    checked = settings.showSlateBefore,
                    durationSeconds = settings.slateBeforeSeconds,
                    onCheckedChange = onShowSlateBeforeChange,
                    onDurationChange = onSlateBeforeSecondsChange
                )

                Spacer(Modifier.height(8.dp))

                SlateDurationOptionRow(
                    label = "Après le clap",
                    checked = settings.showSlateAfter,
                    durationSeconds = settings.slateAfterSeconds,
                    onCheckedChange = onShowSlateAfterChange,
                    onDurationChange = onSlateAfterSecondsChange
                )
            }

            // 3. Display & Brightness
            SettingsSectionCard(title = "Écran & Affichage") {
                SwitchRow(
                    title = "Afficher les infos sur l’écran d’accueil",
                    subtitle = "Date, heure, n° de vidéo, lieu, drone et pilote sur l’écran principal.",
                    checked = settings.showDataScreen,
                    onCheckedChange = onShowDataScreenChange
                )

                Spacer(Modifier.height(8.dp))

                SwitchRow(
                    title = "Luminosité personnalisée pendant le clap",
                    subtitle = "Force la luminosité choisie uniquement durant le clap (100 % par défaut).",
                    checked = settings.useCustomBrightness,
                    onCheckedChange = onUseCustomBrightnessChange
                )

                if (settings.useCustomBrightness) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Luminosité clap", fontSize = 13.sp, color = TextMuted)
                        Text(
                            text = "${settings.clapBrightnessPercent} %",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = settings.clapBrightnessPercent.toFloat(),
                        onValueChange = { onClapBrightnessPercentChange(it.roundToInt()) },
                        valueRange = 20f..100f
                    )
                }
            }

            // 4. Triggering
            SettingsSectionCard(title = "Déclenchement") {
                SwitchRow(
                    title = "Touche Volume physique",
                    subtitle = "Déclenche ou annule le clap avec Volume + / - (pratique avec des gants).",
                    checked = settings.volumeKeyTriggerEnabled,
                    onCheckedChange = onVolumeKeyTriggerChange
                )

                Spacer(Modifier.height(8.dp))
                Text("Délai avant départ", fontSize = 13.sp, color = TextMuted)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 2, 3, 5).forEach { sec ->
                        FilterChip(
                            selected = settings.startDelaySeconds == sec,
                            onClick = { onStartDelayChange(sec) },
                            label = { Text(if (sec == 0) "Aucun" else "$sec s") }
                        )
                    }
                }
            }

            // 5. Audio & Latency Compensation
            SettingsSectionCard(title = "Audio & Synchronisation") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Fréquence du bip", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("1000 Hz par défaut (standard cinéma / broadcast)", fontSize = 12.sp, color = TextMuted)
                    }
                    Text(
                        text = "${settings.beepFrequencyHz} Hz",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.beepFrequencyHz.toFloat(),
                    onValueChange = { raw ->
                        val stepped = ((raw / 100f).roundToInt() * 100).coerceIn(500, 4000)
                        onBeepFrequencyChange(stepped)
                    },
                    valueRange = 500f..4000f
                )
                OutlinedButton(
                    onClick = { onTestBeep(settings.beepFrequencyHz) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Tester le bip (${settings.beepFrequencyHz} Hz)")
                }

                Spacer(Modifier.height(14.dp))

                // Audio latency offset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Compensation latence audio", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    val sign = if (settings.audioOffsetMs > 0) "+" else ""
                    Text(
                        text = "$sign${settings.audioOffsetMs} ms",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.audioOffsetMs.toFloat(),
                    onValueChange = { onAudioOffsetChange(it.roundToInt()) },
                    valueRange = -100f..100f
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAudioOffsetChange((settings.audioOffsetMs - 1).coerceAtLeast(-100)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("-1 ms") }
                    OutlinedButton(
                        onClick = { onAudioOffsetChange(0) },
                        modifier = Modifier.weight(1f)
                    ) { Text("0 ms") }
                    OutlinedButton(
                        onClick = { onAudioOffsetChange((settings.audioOffsetMs + 1).coerceAtMost(100)) },
                        modifier = Modifier.weight(1f)
                    ) { Text("+1 ms") }
                }

                Spacer(Modifier.height(10.dp))

                // Built-in calibration guide card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceVariant),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Comment calibrer la latence audio ?",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            text = "1. Filmez un clap avec votre action-cam (son activé, sans Bluetooth).\n" +
                                "2. Dans votre logiciel de montage, zoomez sur les 2 frames blanches et regardez la forme d’onde du bip.\n" +
                                "• Si le bip démarre APRÈS le début du flash blanc (cas fréquent) : mettez une valeur NÉGATIVE (ex. -15 ms) pour déclencher le son plus tôt.\n" +
                                "• Si le bip démarre AVANT le flash blanc : mettez une valeur POSITIVE (ex. +10 ms).\n" +
                                "Astuce : utilisez toujours le haut-parleur du téléphone (jamais un casque Bluetooth, dont la latence varie de 100 à 300 ms).",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Footer outside all cards: clickable RanxFPV pilot logo + YouTube link + App Version
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://www.youtube.com/@RanxFPV")
                            )
                            runCatching { context.startActivity(intent) }
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ranxfpv_logo),
                        contentDescription = "Chaîne YouTube RanxFPV",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(22.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "RanxFPV",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                }
                Text(
                    text = "CamSync v${BuildConfig.VERSION_NAME}",
                    fontSize = 11.sp,
                    color = TextMuted,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SlateDurationOptionRow(
    label: String,
    checked: Boolean,
    durationSeconds: Int,
    onCheckedChange: (Boolean) -> Unit,
    onDurationChange: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .clickable { onCheckedChange(!checked) }
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (checked) expanded = it },
            modifier = Modifier.width(104.dp)
        ) {
            OutlinedTextField(
                value = "$durationSeconds s",
                onValueChange = {},
                readOnly = true,
                enabled = checked,
                singleLine = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf(1, 2, 3, 4, 5).forEach { sec ->
                    DropdownMenuItem(
                        text = { Text("$sec s") },
                        onClick = {
                            onDurationChange(sec)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Spacer(Modifier.height(8.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 12.sp, color = TextMuted)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
