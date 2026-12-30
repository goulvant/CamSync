package com.goulvant.camsync.data

enum class ActionCamFps(val fps: Int) {
    FPS_30(30),
    FPS_60(60),
    FPS_100(100),
    FPS_120(120);

    companion object {
        fun fromInt(value: Int): ActionCamFps =
            entries.firstOrNull { it.fps == value } ?: FPS_60
    }
}

enum class CountdownStyle(
    val id: String,
    val label: String,
    val description: String
) {
    IMAX_3D(
        id = "imax_3d",
        label = "IMAX 3D",
        description = "Chiffres 3D extrudés qui avancent vers l’écran, halo bleu et flux lumineux."
    ),
    CLASSIC_CINEMA(
        id = "classic_cinema",
        label = "Cinéma classique",
        description = "Réticule SMPTE, double cercle, balayage radar (1 tour/s) et grand chiffre."
    ),
    MODERN_CLEAN(
        id = "modern_clean",
        label = "Moderne / épuré",
        description = "Chiffre haute lisibilité + anneau de progression fluide sur fond noir OLED."
    );

    companion object {
        fun fromId(id: String?): CountdownStyle =
            entries.firstOrNull { it.id == id } ?: IMAX_3D
    }
}

object CamSyncLimits {
    const val MIN_FLIGHT_NUMBER = 1
    const val MAX_FLIGHT_NUMBER = 9999
    const val MAX_FLIGHT_FIELD_LENGTH = 80
    const val MAX_FLIGHT_NOTES_LENGTH = 240
    const val MAX_START_DELAY_SECONDS = 5

    fun sanitizeSingleLine(value: String, maxLength: Int = MAX_FLIGHT_FIELD_LENGTH): String =
        buildString(value.length.coerceAtMost(maxLength)) {
            for (ch in value) {
                if (length >= maxLength) break
                if (ch.code >= 0x20 && ch.code != 0x7F) {
                    append(ch)
                }
            }
        }

    fun sanitizeNotes(value: String, maxLength: Int = MAX_FLIGHT_NOTES_LENGTH): String =
        buildString(value.length.coerceAtMost(maxLength)) {
            for (ch in value) {
                if (length >= maxLength) break
                if (ch == '\n' || (ch.code >= 0x20 && ch.code != 0x7F)) {
                    append(ch)
                }
            }
        }

    fun clampFlightNumber(value: Int): Int =
        value.coerceIn(MIN_FLIGHT_NUMBER, MAX_FLIGHT_NUMBER)

    fun clampStartDelaySeconds(value: Int): Int =
        value.coerceIn(0, MAX_START_DELAY_SECONDS)
}

data class FlightInfo(
    val flightNumber: Int = 1,
    val location: String = "",
    val drone: String = "",
    val pilot: String = "",
    val notes: String = ""
)

data class AppSettings(
    val actionCamFps: ActionCamFps = ActionCamFps.FPS_60,
    val countdownStyle: CountdownStyle = CountdownStyle.IMAX_3D,
    val showDataScreen: Boolean = true,
    val showSlateBefore: Boolean = true,
    val slateBeforeSeconds: Int = 2,
    val showSlateAfter: Boolean = true,
    val slateAfterSeconds: Int = 2,
    val useCustomBrightness: Boolean = true,
    val clapBrightnessPercent: Int = 100,
    val beepFrequencyHz: Int = 1000,
    val audioOffsetMs: Int = 0,
    val startDelaySeconds: Int = 0,
    val volumeKeyTriggerEnabled: Boolean = true,
    val flightInfo: FlightInfo = FlightInfo()
)
