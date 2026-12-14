package com.example.ui

enum class ModTab(val label: String) {
  COMBAT("AIM / FOV"),
  ESP("ESP / HUD"),
  BOOST("120 FPS"),
}

enum class CrosshairStyle(val label: String) {
  TACTICAL("T-PRO"),
  DIAMOND("DIAMOND"),
  PRECISION_DOT("DOT"),
}

enum class LogLevel {
  CMD,
  INFO,
  HEX,
  WARN,
  SUCCESS,
}

data class TerminalLogLine(
  val id: Long,
  val timestamp: String,
  val level: LogLevel,
  val message: String,
)

data class ModMenuUiState(
  val isUnlocked: Boolean = false,
  val activationKeyInput: String = "",
  val keyError: String? = null,
  val isVerifyingKey: Boolean = false,
  val activeTab: ModTab = ModTab.COMBAT,
  val isMenuExpanded: Boolean = true,
  val showHtml5Mode: Boolean = false,
  // Interactive Game Utility Features
  val espBoxEnabled: Boolean = true,
  val espSnaplinesEnabled: Boolean = true,
  val aimbotEnabled: Boolean = true,
  val aimbotSmoothness: Float = 0.72f,
  val fovCircleEnabled: Boolean = true,
  val fovRadiusDp: Float = 112f,
  val proCrosshairEnabled: Boolean = true,
  val crosshairStyle: CrosshairStyle = CrosshairStyle.TACTICAL,
  val fpsBoosterEnabled: Boolean = false,
  val antiLagEnabled: Boolean = false,
  // Live Telemetry
  val currentFps: Int = 59,
  val currentPingMs: Int = 44,
  val frameTimeMs: Float = 16.9f,
  // Python & Memory Injection Terminal
  val terminalLogs: List<TerminalLogLine> = emptyList(),
  val isInjecting: Boolean = false,
  val injectionProgress: Float = 0f,
  val injectionSucceeded: Boolean = false,
)
