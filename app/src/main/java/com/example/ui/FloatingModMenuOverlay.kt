package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanDim
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.NeonCrimsonDim
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelCard
import com.example.ui.theme.PanelGlass
import com.example.ui.theme.TextDim
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.roundToInt

@Composable
fun FloatingModMenuOverlay(
  state: ModMenuUiState,
  onToggleExpand: () -> Unit,
  onSelectTab: (ModTab) -> Unit,
  onToggleEspBox: (Boolean) -> Unit,
  onToggleEspSnaplines: (Boolean) -> Unit,
  onToggleAimbot: (Boolean) -> Unit,
  onSmoothnessChange: (Float) -> Unit,
  onToggleFovCircle: (Boolean) -> Unit,
  onFovRadiusChange: (Float) -> Unit,
  onToggleProCrosshair: (Boolean) -> Unit,
  onSelectCrosshairStyle: (CrosshairStyle) -> Unit,
  onToggleFpsBooster: (Boolean) -> Unit,
  onToggleAntiLag: (Boolean) -> Unit,
  onInjectPythonBypass: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val density = LocalDensity.current

  BoxWithConstraints(
    modifier = modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
  ) {
    val maxWidthPx = with(density) { maxWidth.toPx() }
    val maxHeightPx = with(density) { maxHeight.toPx() }
    val bubbleSizeDp = 58.dp
    val bubbleSizePx = with(density) { bubbleSizeDp.toPx() }
    val edgePadPx = with(density) { 12.dp.toPx() }

    var bubbleX by remember { mutableFloatStateOf(edgePadPx) }
    var bubbleY by remember { mutableFloatStateOf(with(density) { 88.dp.toPx() }) }

    // Keep bubble safely clamped on configuration / rotation changes
    LaunchedEffect(maxWidthPx, maxHeightPx) {
      bubbleX = bubbleX.coerceIn(edgePadPx, (maxWidthPx - bubbleSizePx - edgePadPx).coerceAtLeast(edgePadPx))
      bubbleY = bubbleY.coerceIn(edgePadPx, (maxHeightPx - bubbleSizePx - edgePadPx).coerceAtLeast(edgePadPx))
    }

    // Collapsible Floating Cyberpunk ImGui Mod Menu Panel
    AnimatedVisibility(
      visible = state.isMenuExpanded,
      enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(200)),
      exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(150)),
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
      CyberModPanel(
        state = state,
        onMinimize = onToggleExpand,
        onSelectTab = onSelectTab,
        onToggleEspBox = onToggleEspBox,
        onToggleEspSnaplines = onToggleEspSnaplines,
        onToggleAimbot = onToggleAimbot,
        onSmoothnessChange = onSmoothnessChange,
        onToggleFovCircle = onToggleFovCircle,
        onFovRadiusChange = onFovRadiusChange,
        onToggleProCrosshair = onToggleProCrosshair,
        onSelectCrosshairStyle = onSelectCrosshairStyle,
        onToggleFpsBooster = onToggleFpsBooster,
        onToggleAntiLag = onToggleAntiLag,
        onInjectPythonBypass = onInjectPythonBypass,
      )
    }

    // Draggable Floating Bubble Icon (always pinned above the overlay)
    val pulseTransition = rememberInfiniteTransition(label = "bubble_pulse")
    val ringAlpha by
      pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "ring_alpha",
      )

    Box(
      modifier =
        Modifier.offset { IntOffset(bubbleX.roundToInt(), bubbleY.roundToInt()) }
          .size(bubbleSizeDp)
          .shadow(elevation = 14.dp, shape = CircleShape, spotColor = NeonCrimson)
          .clip(CircleShape)
          .background(
            Brush.radialGradient(
              colors = listOf(PanelCard, VoidBlack)
            )
          )
          .border(
            width = 2.dp,
            brush =
              Brush.sweepGradient(
                colors =
                  listOf(
                    ElectricCyan.copy(alpha = ringAlpha),
                    NeonCrimson.copy(alpha = ringAlpha),
                    ElectricCyan.copy(alpha = ringAlpha),
                  )
              ),
            shape = CircleShape,
          )
          .pointerInput(maxWidthPx, maxHeightPx) {
            detectDragGestures { change, dragAmount ->
              change.consume()
              bubbleX =
                (bubbleX + dragAmount.x).coerceIn(
                  edgePadPx,
                  (maxWidthPx - bubbleSizePx - edgePadPx).coerceAtLeast(edgePadPx),
                )
              bubbleY =
                (bubbleY + dragAmount.y).coerceIn(
                  edgePadPx,
                  (maxHeightPx - bubbleSizePx - edgePadPx).coerceAtLeast(edgePadPx),
                )
            }
          }
          .clickable(onClick = onToggleExpand)
          .testTag("floating_bubble_button"),
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Filled.CenterFocusStrong,
        contentDescription = stringResource(R.string.cd_floating_bubble),
        tint = if (state.isMenuExpanded) ElectricCyan else NeonCrimson,
        modifier = Modifier.size(28.dp),
      )

      // Status dot showing active Python hook
      Box(
        modifier =
          Modifier.align(Alignment.TopEnd)
            .padding(8.dp)
            .size(10.dp)
            .clip(CircleShape)
            .background(if (state.injectionSucceeded) MatrixGreen else NeonCrimson)
            .border(1.dp, VoidBlack, CircleShape)
      )
    }
  }
}

@Composable
private fun CyberModPanel(
  state: ModMenuUiState,
  onMinimize: () -> Unit,
  onSelectTab: (ModTab) -> Unit,
  onToggleEspBox: (Boolean) -> Unit,
  onToggleEspSnaplines: (Boolean) -> Unit,
  onToggleAimbot: (Boolean) -> Unit,
  onSmoothnessChange: (Float) -> Unit,
  onToggleFovCircle: (Boolean) -> Unit,
  onFovRadiusChange: (Float) -> Unit,
  onToggleProCrosshair: (Boolean) -> Unit,
  onSelectCrosshairStyle: (CrosshairStyle) -> Unit,
  onToggleFpsBooster: (Boolean) -> Unit,
  onToggleAntiLag: (Boolean) -> Unit,
  onInjectPythonBypass: () -> Unit,
) {
  Surface(
    modifier =
      Modifier.fillMaxWidth()
        .widthIn(max = 460.dp)
        .heightIn(max = 520.dp)
        .testTag("mod_menu_panel"),
    shape = RoundedCornerShape(18.dp),
    color = PanelGlass,
    border =
      BorderStroke(
        width = 1.2.dp,
        brush = Brush.linearGradient(listOf(ElectricCyan.copy(alpha = 0.85f), PanelBorder, NeonCrimson.copy(alpha = 0.85f))),
      ),
    shadowElevation = 20.dp,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Header Bar
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .background(
              Brush.horizontalGradient(
                listOf(ElectricCyanDim, PanelCard.copy(alpha = 0.9f), NeonCrimsonDim)
              )
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Filled.DragIndicator,
            contentDescription = null,
            tint = ElectricCyan,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Column {
            Text(
              text = "CYBERHUD // IMGUI v4.2",
              style = MaterialTheme.typography.titleMedium,
              color = TextPrimary,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                if (state.injectionSucceeded) "PY_HOOK: VERIFIED • arm64-v8a"
                else "VIP ACTIVE • SANDBOX READY",
              style = MaterialTheme.typography.labelSmall,
              color = if (state.injectionSucceeded) MatrixGreen else ElectricCyan,
            )
          }
        }

        IconButton(
          onClick = onMinimize,
          modifier = Modifier.size(40.dp).testTag("collapse_menu_button"),
        ) {
          Icon(
            imageVector = Icons.Filled.CloseFullscreen,
            contentDescription = stringResource(R.string.cd_collapse_menu),
            tint = TextSecondary,
            modifier = Modifier.size(18.dp),
          )
        }
      }

      // Navigation Tabs
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        ModTab.entries.forEach { tab ->
          val selected = state.activeTab == tab
          Surface(
            onClick = { onSelectTab(tab) },
            modifier = Modifier.weight(1f).height(38.dp).testTag("tab_${tab.name.lowercase()}"),
            shape = RoundedCornerShape(10.dp),
            color = if (selected) NeonCrimsonDim else PanelCard.copy(alpha = 0.65f),
            border =
              BorderStroke(
                width = 1.dp,
                color = if (selected) NeonCrimson else PanelBorder,
              ),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = tab.label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) TextPrimary else TextSecondary,
              )
            }
          }
        }
      }

      HorizontalDivider(color = PanelBorder.copy(alpha = 0.6f))

      // Scrollable Controls Area
      Column(
        modifier =
          Modifier.weight(1f, fill = false)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (state.activeTab) {
          ModTab.COMBAT -> {
            CyberToggleRow(
              title = "Aimbot Smooth Lock",
              subtitle = "Magnetic reticle tracking inside active FOV",
              checked = state.aimbotEnabled,
              accent = NeonCrimson,
              tag = "toggle_aimbot",
              onCheckedChange = onToggleAimbot,
            )
            CyberSliderRow(
              label = "Aimbot Smoothness",
              valueDisplay = "${(state.aimbotSmoothness * 100).roundToInt()}%",
              value = state.aimbotSmoothness,
              valueRange = 0.1f..1.0f,
              accent = NeonCrimson,
              tag = "slider_smoothness",
              onValueChange = onSmoothnessChange,
            )
            CyberToggleRow(
              title = "FOV Circle Overlay",
              subtitle = "Dynamic targeting ring in center HUD",
              checked = state.fovCircleEnabled,
              accent = ElectricCyan,
              tag = "toggle_fov",
              onCheckedChange = onToggleFovCircle,
            )
            CyberSliderRow(
              label = "FOV Circle Radius",
              valueDisplay = "${state.fovRadiusDp.roundToInt()} dp",
              value = state.fovRadiusDp,
              valueRange = 48f..170f,
              accent = ElectricCyan,
              tag = "slider_fov_radius",
              onValueChange = onFovRadiusChange,
            )
          }

          ModTab.ESP -> {
            CyberToggleRow(
              title = "ESP Box & Player Info",
              subtitle = "Live enemy hitboxes, HP bars & distance tags",
              checked = state.espBoxEnabled,
              accent = NeonCrimson,
              tag = "toggle_esp_box",
              onCheckedChange = onToggleEspBox,
            )
            CyberToggleRow(
              title = "ESP Target Snaplines",
              subtitle = "Top-HUD vector lines to tracked entities",
              checked = state.espSnaplinesEnabled,
              accent = ElectricCyan,
              tag = "toggle_esp_snaplines",
              onCheckedChange = onToggleEspSnaplines,
            )
            CyberToggleRow(
              title = "Custom Pro Crosshair",
              subtitle = "Precision center-screen tactical reticle",
              checked = state.proCrosshairEnabled,
              accent = ElectricCyan,
              tag = "toggle_pro_crosshair",
              onCheckedChange = onToggleProCrosshair,
            )
            if (state.proCrosshairEnabled) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                CrosshairStyle.entries.forEach { style ->
                  val active = state.crosshairStyle == style
                  Surface(
                    onClick = { onSelectCrosshairStyle(style) },
                    modifier = Modifier.weight(1f).height(34.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = if (active) ElectricCyanDim else PanelCard,
                    border = BorderStroke(1.dp, if (active) ElectricCyan else PanelBorder),
                  ) {
                    Box(contentAlignment = Alignment.Center) {
                      Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) ElectricCyan else TextSecondary,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                      )
                    }
                  }
                }
              }
            }
          }

          ModTab.BOOST -> {
            CyberToggleRow(
              title = "120 FPS Frame Booster",
              subtitle = "Unlocks 120Hz frame pacing in top HUD",
              checked = state.fpsBoosterEnabled,
              accent = MatrixGreen,
              tag = "toggle_fps_booster",
              onCheckedChange = onToggleFpsBooster,
            )
            CyberToggleRow(
              title = "Anti-Lag Ping Stabilizer",
              subtitle = "Reduces simulated network jitter & frame drops",
              checked = state.antiLagEnabled,
              accent = ElectricCyan,
              tag = "toggle_anti_lag",
              onCheckedChange = onToggleAntiLag,
            )
            Surface(
              modifier = Modifier.fillMaxWidth(),
              shape = RoundedCornerShape(10.dp),
              color = PanelCard,
              border = BorderStroke(1.dp, PanelBorder),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                TelemetryMetric(label = "FPS", value = "${state.currentFps}", accent = MatrixGreen)
                TelemetryMetric(label = "PING", value = "${state.currentPingMs}ms", accent = ElectricCyan)
                TelemetryMetric(
                  label = "FRAME",
                  value = String.format(java.util.Locale.US, "%.1fms", state.frameTimeMs),
                  accent = AmberAlert,
                )
              }
            }
          }
        }
      }

      HorizontalDivider(color = PanelBorder.copy(alpha = 0.7f))

      // Docked Realistic Python & Memory Injection Terminal at bottom of menu
      PythonInjectionTerminal(
        state = state,
        onInjectClick = onInjectPythonBypass,
      )
    }
  }
}

@Composable
private fun CyberToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  accent: Color,
  tag: String,
  onCheckedChange: (Boolean) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = PanelCard.copy(alpha = 0.78f),
    border =
      BorderStroke(
        width = 1.dp,
        color = if (checked) accent.copy(alpha = 0.55f) else PanelBorder,
      ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.SemiBold,
          color = TextPrimary,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(tag),
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = VoidBlack,
            checkedTrackColor = accent,
            uncheckedThumbColor = TextSecondary,
            uncheckedTrackColor = VoidBlack,
            uncheckedBorderColor = PanelBorder,
          ),
      )
    }
  }
}

@Composable
private fun CyberSliderRow(
  label: String,
  valueDisplay: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  accent: Color,
  tag: String,
  onValueChange: (Float) -> Unit,
) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(12.dp),
    color = PanelCard.copy(alpha = 0.78f),
    border = BorderStroke(1.dp, PanelBorder),
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = label,
          style = MaterialTheme.typography.bodyMedium,
          color = TextPrimary,
        )
        Text(
          text = valueDisplay,
          style = MaterialTheme.typography.labelMedium,
          color = accent,
          fontWeight = FontWeight.Bold,
        )
      }
      Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        modifier = Modifier.fillMaxWidth().height(32.dp).testTag(tag),
        colors =
          SliderDefaults.colors(
            thumbColor = accent,
            activeTrackColor = accent,
            inactiveTrackColor = PanelBorder,
          ),
      )
    }
  }
}

@Composable
private fun TelemetryMetric(label: String, value: String, accent: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextDim)
    Text(
      text = value,
      style = MaterialTheme.typography.titleMedium,
      color = accent,
      fontWeight = FontWeight.Bold,
    )
  }
}

@Composable
private fun PythonInjectionTerminal(
  state: ModMenuUiState,
  onInjectClick: () -> Unit,
) {
  val listState = rememberLazyListState()

  LaunchedEffect(state.terminalLogs.size) {
    if (state.terminalLogs.isNotEmpty()) {
      listState.animateScrollToItem(state.terminalLogs.lastIndex)
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .background(VoidBlack.copy(alpha = 0.88f))
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Filled.Terminal,
          contentDescription = null,
          tint = ElectricCyan,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = "PYTHON MEMORY TERMINAL // pymem + frida",
          style = MaterialTheme.typography.labelSmall,
          color = ElectricCyan,
          fontWeight = FontWeight.Bold,
        )
      }
      Text(
        text = if (state.injectionSucceeded) "HOOKED" else if (state.isInjecting) "INJECTING" else "IDLE",
        style = MaterialTheme.typography.labelSmall,
        color = if (state.injectionSucceeded) MatrixGreen else if (state.isInjecting) AmberAlert else TextDim,
      )
    }

    // Auto-scrolling console log box
    Surface(
      modifier = Modifier.fillMaxWidth().height(104.dp),
      shape = RoundedCornerShape(8.dp),
      color = Color(0xFF04060A),
      border = BorderStroke(1.dp, PanelBorder.copy(alpha = 0.8f)),
    ) {
      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        items(state.terminalLogs, key = { it.id }) { line ->
          val lineColor =
            when (line.level) {
              LogLevel.CMD -> ElectricCyan
              LogLevel.INFO -> TextSecondary
              LogLevel.HEX -> Color(0xFFFF7A93)
              LogLevel.WARN -> AmberAlert
              LogLevel.SUCCESS -> MatrixGreen
            }
          Text(
            text = "[${line.timestamp}] ${line.message}",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            color = lineColor,
          )
        }
      }
    }

    if (state.isInjecting || state.injectionProgress > 0f) {
      LinearProgressIndicator(
        progress = { state.injectionProgress },
        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
        color = if (state.injectionSucceeded) MatrixGreen else NeonCrimson,
        trackColor = PanelCard,
      )
    }

    Button(
      onClick = onInjectClick,
      enabled = !state.isInjecting,
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("inject_python_button"),
      shape = RoundedCornerShape(10.dp),
      colors =
        ButtonDefaults.buttonColors(
          containerColor = if (state.injectionSucceeded) MatrixGreen.copy(alpha = 0.18f) else NeonCrimson,
          contentColor = if (state.injectionSucceeded) MatrixGreen else TextPrimary,
          disabledContainerColor = PanelCard,
          disabledContentColor = ElectricCyan,
        ),
      border =
        if (state.injectionSucceeded) BorderStroke(1.2.dp, MatrixGreen)
        else BorderStroke(1.dp, NeonCrimson),
    ) {
      Icon(
        imageVector = Icons.Filled.PlayArrow,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text =
          when {
            state.isInjecting -> "EXECUTING core_hook.py..."
            state.injectionSucceeded -> "SUCCESS! RE-RUN PYTHON BYPASS"
            else -> "INJECT PYTHON BYPASS"
          },
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
      )
    }
  }
}
