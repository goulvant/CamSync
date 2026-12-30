package com.goulvant.camsync.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.goulvant.camsync.R
import com.goulvant.camsync.data.ActionCamFps
import com.goulvant.camsync.data.AppSettings
import com.goulvant.camsync.data.CamSyncLimits
import com.goulvant.camsync.data.FlightInfo
import com.goulvant.camsync.engine.ClapTimingCalculator
import com.goulvant.camsync.ui.theme.BorderSubtle
import com.goulvant.camsync.ui.theme.SlateBg
import com.goulvant.camsync.ui.theme.SlateSurface
import com.goulvant.camsync.ui.theme.SlateSurfaceVariant
import com.goulvant.camsync.ui.theme.TextMuted
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: AppSettings,
    currentScreenHz: Float,
    onFpsChange: (ActionCamFps) -> Unit,
    onDelayChange: (Int) -> Unit,
    onFlightInfoChange: (FlightInfo) -> Unit,
    onStartClap: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000L)
        }
    }

    var isEditingSlate by rememberSaveable { mutableStateOf(false) }

    val previewPlan = remember(settings.actionCamFps, currentScreenHz) {
        ClapTimingCalculator.calculate(settings.actionCamFps.fps, currentScreenHz)
    }

    Scaffold(
        containerColor = SlateBg,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateBg,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_camsync_logo),
                            contentDescription = "Logo CamSync",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "CamSync",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = SlateSurfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = settings.countdownStyle.label,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        // Pilot logo centered between countdown style badge and Settings icon
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_ranxfpv_logo),
                                contentDescription = "RanxFPV",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Paramètres",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (!settings.showDataScreen) {
            QuickClapLayout(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                settings = settings,
                previewPlanText = "${previewPlan.screenHz.toInt()} Hz · ${previewPlan.whiteFlashScreenFrames} img (${String.format(Locale.US, "%.1f", previewPlan.actualFlashDurationMs)} ms)",
                onFpsChange = onFpsChange,
                onDelayChange = onDelayChange,
                onStartClap = onStartClap
            )
        } else if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left column: Cinema Slate (Date/Time + Flight Info)
                Column(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                ) {
                    FlightSlateCard(
                        now = now,
                        flightInfo = settings.flightInfo,
                        isEditing = isEditingSlate,
                        onToggleEdit = { isEditingSlate = !isEditingSlate },
                        onFlightInfoChange = onFlightInfoChange
                    )
                }

                // Right column: Controls + Big CLAP button
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ControlsCard(
                        settings = settings,
                        previewPlanText = "${previewPlan.screenHz.toInt()} Hz → ${previewPlan.whiteFlashScreenFrames} img (${String.format(Locale.US, "%.1f", previewPlan.actualFlashDurationMs)} ms)",
                        onFpsChange = onFpsChange,
                        onDelayChange = onDelayChange
                    )
                    Spacer(Modifier.height(12.dp))
                    StartClapButton(
                        volumeEnabled = settings.volumeKeyTriggerEnabled,
                        onClick = onStartClap
                    )
                }
            }
        } else {
            // Portrait layout
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FlightSlateCard(
                    now = now,
                    flightInfo = settings.flightInfo,
                    isEditing = isEditingSlate,
                    onToggleEdit = { isEditingSlate = !isEditingSlate },
                    onFlightInfoChange = onFlightInfoChange
                )

                ControlsCard(
                    settings = settings,
                    previewPlanText = "${previewPlan.screenHz.toInt()} Hz → ${previewPlan.whiteFlashScreenFrames} img (${String.format(Locale.US, "%.1f", previewPlan.actualFlashDurationMs)} ms)",
                    onFpsChange = onFpsChange,
                    onDelayChange = onDelayChange
                )

                Spacer(Modifier.height(4.dp))

                StartClapButton(
                    volumeEnabled = settings.volumeKeyTriggerEnabled,
                    onClick = onStartClap
                )

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun QuickClapLayout(
    modifier: Modifier,
    settings: AppSettings,
    previewPlanText: String,
    onFpsChange: (ActionCamFps) -> Unit,
    onDelayChange: (Int) -> Unit,
    onStartClap: () -> Unit
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Mode clap rapide (écran de données masqué)",
            color = TextMuted,
            fontSize = 13.sp
        )
        ControlsCard(
            settings = settings,
            previewPlanText = previewPlanText,
            onFpsChange = onFpsChange,
            onDelayChange = onDelayChange
        )
        StartClapButton(
            volumeEnabled = settings.volumeKeyTriggerEnabled,
            onClick = onStartClap
        )
    }
}

@Composable
private fun FlightSlateCard(
    now: LocalDateTime,
    flightInfo: FlightInfo,
    isEditing: Boolean,
    onToggleEdit: () -> Unit,
    onFlightInfoChange: (FlightInfo) -> Unit
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header row: Date/Time + Edit toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = now.format(dateFormatter),
                        color = TextMuted,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = now.format(timeFormatter),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Flight # stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        color = SlateSurfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (flightInfo.flightNumber > 1) {
                                        onFlightInfoChange(flightInfo.copy(flightNumber = flightInfo.flightNumber - 1))
                                    }
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Vidéo -1", modifier = Modifier.size(18.dp))
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            ) {
                                Text("VIDÉO", fontSize = 10.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "#${flightInfo.flightNumber.toString().padStart(2, '0')}",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (flightInfo.flightNumber < CamSyncLimits.MAX_FLIGHT_NUMBER) {
                                        onFlightInfoChange(
                                            flightInfo.copy(
                                                flightNumber = CamSyncLimits.clampFlightNumber(flightInfo.flightNumber + 1)
                                            )
                                        )
                                    }
                                },
                                enabled = flightInfo.flightNumber < CamSyncLimits.MAX_FLIGHT_NUMBER,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Vidéo +1", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (!isEditing) {
                // High-contrast camera-readable slate view
                SlateReadRow("LIEU / SPOT", flightInfo.location.ifBlank { "—" })
                SlateReadRow("DRONE / QUAD", flightInfo.drone.ifBlank { "—" })
                SlateReadRow("PILOTE", flightInfo.pilot.ifBlank { "—" })
                if (flightInfo.notes.isNotBlank()) {
                    SlateReadRow("REMARQUES", flightInfo.notes)
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(onClick = onToggleEdit) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Modifier les infos")
                    }
                }
            } else {
                // Synchronous local state prevents async DataStore roundtrips from disrupting GBoard / IME cursor
                var draftLocation by remember { mutableStateOf(flightInfo.location) }
                var draftDrone by remember { mutableStateOf(flightInfo.drone) }
                var draftPilot by remember { mutableStateOf(flightInfo.pilot) }
                var draftNotes by remember { mutableStateOf(flightInfo.notes) }

                fun commitDraft() {
                    onFlightInfoChange(
                        flightInfo.copy(
                            location = CamSyncLimits.sanitizeSingleLine(draftLocation.trim()),
                            drone = CamSyncLimits.sanitizeSingleLine(draftDrone.trim()),
                            pilot = CamSyncLimits.sanitizeSingleLine(draftPilot.trim()),
                            notes = CamSyncLimits.sanitizeNotes(draftNotes.trim())
                        )
                    )
                }

                DisposableEffect(Unit) {
                    onDispose { commitDraft() }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = draftLocation,
                        onValueChange = { draftLocation = CamSyncLimits.sanitizeSingleLine(it) },
                        label = { Text("Lieu / Spot") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = draftDrone,
                            onValueChange = { draftDrone = CamSyncLimits.sanitizeSingleLine(it) },
                            label = { Text("Drone / Quad") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = draftPilot,
                            onValueChange = { draftPilot = CamSyncLimits.sanitizeSingleLine(it) },
                            label = { Text("Pilote") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = draftNotes,
                        onValueChange = { draftNotes = CamSyncLimits.sanitizeNotes(it) },
                        label = { Text("Remarques / Notes") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(
                            onClick = {
                                commitDraft()
                                onToggleEdit()
                            }
                        ) {
                            Text("Terminer")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlateReadRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextMuted,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ControlsCard(
    settings: AppSettings,
    previewPlanText: String,
    onFpsChange: (ActionCamFps) -> Unit,
    onDelayChange: (Int) -> Unit
) {
    var fpsExpanded by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Action-Cam FPS dropdown
            ExposedDropdownMenuBox(
                expanded = fpsExpanded,
                onExpandedChange = { fpsExpanded = it }
            ) {
                OutlinedTextField(
                    value = "${settings.actionCamFps.fps} fps (Action-cam)",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Cadence Action-cam") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fpsExpanded) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = fpsExpanded,
                    onDismissRequest = { fpsExpanded = false }
                ) {
                    ActionCamFps.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text("${option.fps} fps") },
                            onClick = {
                                onFpsChange(option)
                                fpsExpanded = false
                            }
                        )
                    }
                }
            }

            // Screen timing readout
            Text(
                text = "Écran : $previewPlanText",
                fontSize = 12.sp,
                color = TextMuted,
                fontFamily = FontFamily.Monospace
            )

            // Optional start delay chips
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Délai :", fontSize = 12.sp, color = TextMuted)
                listOf(0, 2, 3, 5).forEach { sec ->
                    FilterChip(
                        selected = settings.startDelaySeconds == sec,
                        onClick = { onDelayChange(sec) },
                        label = { Text(if (sec == 0) "0 s" else "${sec} s", fontSize = 12.sp) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StartClapButton(
    volumeEnabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "LANCER LE CLAP",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
        if (volumeEnabled) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Astuce : appuyez sur Volume + ou - pour déclencher",
                fontSize = 12.sp,
                color = TextMuted
            )
        }
    }
}
