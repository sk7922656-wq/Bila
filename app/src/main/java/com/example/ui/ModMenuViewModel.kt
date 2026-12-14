package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ModMenuViewModel : ViewModel() {

  private val _uiState = MutableStateFlow(ModMenuUiState())
  val uiState: StateFlow<ModMenuUiState> = _uiState.asStateFlow()

  private var logSequence = 0L
  private val timeFormatter = SimpleDateFormat("HH:mm:ss", Locale.US)

  init {
    appendLog(LogLevel.INFO, "CyberHUD Sandbox v4.2 initialized (arm64-v8a)")
    appendLog(LogLevel.INFO, "Awaiting VIP license token & python3 core_hook attach...")
    startTelemetryTicker()
  }

  private fun startTelemetryTicker() {
    viewModelScope.launch {
      while (true) {
        delay(550L)
        _uiState.update { state ->
          val boosted = state.fpsBoosterEnabled
          val antiLag = state.antiLagEnabled
          val fps =
            if (boosted) {
              Random.nextInt(117, 121)
            } else {
              Random.nextInt(54, 62)
            }
          val ping =
            when {
              boosted && antiLag -> Random.nextInt(11, 16)
              boosted || antiLag -> Random.nextInt(18, 26)
              else -> Random.nextInt(39, 53)
            }
          val frameMs = if (fps > 0) (1000f / fps) else 16.6f
          state.copy(currentFps = fps, currentPingMs = ping, frameTimeMs = frameMs)
        }
      }
    }
  }

  fun onActivationKeyChanged(value: String) {
    _uiState.update { it.copy(activationKeyInput = value.uppercase(), keyError = null) }
  }

  fun generateVipKey() {
    val hexA = Random.nextInt(0x1000, 0xFFFF).toString(16).uppercase()
    val hexB = Random.nextInt(0x1000, 0xFFFF).toString(16).uppercase()
    val generated = "VIP-CYBER-$hexA-$hexB-ARM64"
    _uiState.update { it.copy(activationKeyInput = generated, keyError = null) }
  }

  fun verifyAndUnlock() {
    val key = _uiState.value.activationKeyInput.trim()
    if (key.length < 8 || (!key.startsWith("VIP-") && !key.startsWith("CYBER-"))) {
      _uiState.update {
        it.copy(keyError = "Invalid token. Tap GET KEY to auto-fill a valid VIP license.")
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isVerifyingKey = true, keyError = null) }
      delay(420L)
      _uiState.update {
        it.copy(isVerifyingKey = false, isUnlocked = true, isMenuExpanded = true)
      }
      appendLog(LogLevel.SUCCESS, "VIP Key verified: ${key.take(14)}*** [ACCESS GRANTED]")
    }
  }

  fun lockSession() {
    _uiState.update { it.copy(isUnlocked = false, showHtml5Mode = false) }
  }

  fun toggleMenuExpanded() {
    _uiState.update { it.copy(isMenuExpanded = !it.isMenuExpanded) }
  }

  fun setMenuExpanded(expanded: Boolean) {
    _uiState.update { it.copy(isMenuExpanded = expanded) }
  }

  fun selectTab(tab: ModTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun toggleHtml5Mode(enabled: Boolean) {
    _uiState.update { it.copy(showHtml5Mode = enabled) }
  }

  fun toggleEspBox(enabled: Boolean) {
    _uiState.update { it.copy(espBoxEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[CFG] ESP_Hitbox_Renderer -> ${if (enabled) "ACTIVE" else "DISABLED"}",
    )
  }

  fun toggleEspSnaplines(enabled: Boolean) {
    _uiState.update { it.copy(espSnaplinesEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[CFG] ESP_Snaplines -> ${if (enabled) "ENABLED" else "DISABLED"}",
    )
  }

  fun toggleAimbot(enabled: Boolean) {
    _uiState.update { it.copy(aimbotEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[CFG] Aim_Assist_SmoothLock -> ${if (enabled) "ARMED" else "STANDBY"}",
    )
  }

  fun setAimbotSmoothness(value: Float) {
    val clamped = value.coerceIn(0.1f, 1f)
    _uiState.update { it.copy(aimbotSmoothness = clamped) }
  }

  fun toggleFovCircle(enabled: Boolean) {
    _uiState.update { it.copy(fovCircleEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[CFG] FOV_Circle_Overlay -> ${if (enabled) "VISIBLE" else "HIDDEN"}",
    )
  }

  fun setFovRadius(dp: Float) {
    _uiState.update { it.copy(fovRadiusDp = dp.coerceIn(48f, 170f)) }
  }

  fun toggleProCrosshair(enabled: Boolean) {
    _uiState.update { it.copy(proCrosshairEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[CFG] Pro_Reticle -> ${if (enabled) "LOCKED_CENTER" else "OFF"}",
    )
  }

  fun selectCrosshairStyle(style: CrosshairStyle) {
    _uiState.update { it.copy(crosshairStyle = style) }
    appendLog(LogLevel.INFO, "[CFG] Reticle_Preset -> ${style.label}")
  }

  fun toggleFpsBooster(enabled: Boolean) {
    _uiState.update { it.copy(fpsBoosterEnabled = enabled) }
    appendLog(
      if (enabled) LogLevel.SUCCESS else LogLevel.WARN,
      if (enabled) "[SYS] 120Hz Frame-Pacing & GPU Boost -> ENGAGED"
      else "[SYS] 120Hz Booster -> REVERTED TO 60Hz",
    )
  }

  fun toggleAntiLag(enabled: Boolean) {
    _uiState.update { it.copy(antiLagEnabled = enabled) }
    appendLog(
      LogLevel.INFO,
      "[NET] TCP_NODELAY & Packet Prioritizer -> ${if (enabled) "ON" else "OFF"}",
    )
  }

  fun runPythonBypassInjection() {
    if (_uiState.value.isInjecting) return

    viewModelScope.launch {
      _uiState.update {
        it.copy(isInjecting = true, injectionProgress = 0.05f, injectionSucceeded = false)
      }

      val steps =
        listOf(
          Triple(LogLevel.CMD, "$ python3 core_hook.py --arch arm64-v8a --sandbox", 0.14f),
          Triple(LogLevel.INFO, "[*] Loading pymem_arm64 & frida-gadget v16.5.2...", 0.28f),
          Triple(LogLevel.INFO, "[*] Resolving target PID: 18492 (com.cyberarena.sim)", 0.40f),
          Triple(LogLevel.HEX, "[+] Mapped libil2cpp.so base @ 0x7B4E200000 (r-xp)", 0.54f),
          Triple(LogLevel.HEX, "[+] Offset ESP_WorldToScreen -> 0x02A4F1C8", 0.66f),
          Triple(LogLevel.HEX, "[+] Offset Aim_FOV_Vector    -> 0x018C9040", 0.77f),
          Triple(LogLevel.WARN, "[*] Verifying CRC32 anti-cheat integrity tables...", 0.87f),
          Triple(LogLevel.HEX, "[+] Patching libanogs.so checksum gate (4 bytes NOP)", 0.95f),
          Triple(
            LogLevel.SUCCESS,
            "[✔] SUCCESS! Python memory hooks active & verified (12.4ms)",
            1.0f,
          ),
        )

      for ((level, msg, progress) in steps) {
        delay(Random.nextLong(220L, 410L))
        appendLog(level, msg)
        _uiState.update { it.copy(injectionProgress = progress) }
      }

      _uiState.update {
        it.copy(isInjecting = false, injectionSucceeded = true, injectionProgress = 1f)
      }
    }
  }

  private fun appendLog(level: LogLevel, message: String) {
    val ts = timeFormatter.format(Date())
    val line = TerminalLogLine(id = ++logSequence, timestamp = ts, level = level, message = message)
    _uiState.update { state ->
      val updated = (state.terminalLogs + line).takeLast(60)
      state.copy(terminalLogs = updated)
    }
  }
}
