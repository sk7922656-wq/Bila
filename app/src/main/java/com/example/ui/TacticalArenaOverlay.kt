package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberAlert
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private data class SimulatedTarget(
  val tag: String,
  val xNorm: Float,
  val yNorm: Float,
  val hp: Int,
  val distanceMeters: Int,
)

@Composable
fun TacticalArenaOverlay(
  state: ModMenuUiState,
  onSwitchHtml5: () -> Unit,
  onExportHtml: () -> Unit,
  onLockSession: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var simTimeSec by remember { mutableFloatStateOf(0f) }
  val textMeasurer = rememberTextMeasurer()

  LaunchedEffect(Unit) {
    var startNs = 0L
    while (true) {
      withFrameNanos { frameNs ->
        if (startNs == 0L) startNs = frameNs
        simTimeSec = (frameNs - startNs) / 1_000_000_000f
      }
    }
  }

  Box(modifier = modifier.fillMaxSize().background(VoidBlack)) {
    // Live Tactical Arena Canvas (ESP Boxes, Aimbot FOV Circle, Pro Crosshair)
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val center = Offset(w / 2f, h / 2f)

      // Tactical radial backdrop & cyber perspective grid
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF10192B), VoidBlack),
            center = center,
            radius = size.maxDimension * 0.72f,
          )
      )

      val gridStep = 48.dp.toPx()
      var gx = (w % gridStep) / 2f
      while (gx < w) {
        drawLine(
          color = PanelBorder.copy(alpha = 0.25f),
          start = Offset(gx, 0f),
          end = Offset(gx, h),
          strokeWidth = 1f,
        )
        gx += gridStep
      }
      var gy = (h % gridStep) / 2f
      while (gy < h) {
        drawLine(
          color = PanelBorder.copy(alpha = 0.25f),
          start = Offset(0f, gy),
          end = Offset(w, gy),
          strokeWidth = 1f,
        )
        gy += gridStep
      }

      // Subtle radar range rings
      drawCircle(
        color = ElectricCyan.copy(alpha = 0.08f),
        radius = size.minDimension * 0.42f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )
      drawCircle(
        color = ElectricCyan.copy(alpha = 0.06f),
        radius = size.minDimension * 0.65f,
        center = center,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Compute smoothly moving simulated enemy bots
      val targets =
        listOf(
          SimulatedTarget(
            tag = "SPECTRE_01",
            xNorm = 0.5f + 0.28f * cos(simTimeSec * 0.85f),
            yNorm = 0.46f + 0.17f * sin(simTimeSec * 1.25f),
            hp = (72 + 24 * sin(simTimeSec * 0.9f)).roundToInt().coerceIn(18, 100),
            distanceMeters = (28 + 11 * sin(simTimeSec * 0.7f)).roundToInt(),
          ),
          SimulatedTarget(
            tag = "VORTEX_02",
            xNorm = 0.26f + 0.16f * sin(simTimeSec * 0.65f + 1.2f),
            yNorm = 0.30f + 0.12f * cos(simTimeSec * 0.95f),
            hp = (58 + 30 * cos(simTimeSec * 0.7f)).roundToInt().coerceIn(15, 100),
            distanceMeters = (45 + 14 * cos(simTimeSec * 0.5f)).roundToInt(),
          ),
          SimulatedTarget(
            tag = "NYX_03",
            xNorm = 0.74f + 0.14f * cos(simTimeSec * 0.75f + 2.4f),
            yNorm = 0.63f + 0.14f * sin(simTimeSec * 1.05f + 0.8f),
            hp = (84 + 14 * sin(simTimeSec * 1.1f)).roundToInt().coerceIn(22, 100),
            distanceMeters = (19 + 8 * sin(simTimeSec * 0.8f)).roundToInt(),
          ),
        )

      val fovRadiusPx = state.fovRadiusDp.dp.toPx()
      var lockedTargetCenter: Offset? = null
      var bestDistance = Float.MAX_VALUE

      targets.forEach { target ->
        val tx = target.xNorm * w
        val ty = target.yNorm * h
        val boxW = 58.dp.toPx()
        val boxH = 96.dp.toPx()
        val topLeft = Offset(tx - boxW / 2f, ty - boxH / 2f)
        val headCenter = Offset(tx, ty - boxH * 0.32f)

        val distToCenter = hypot(headCenter.x - center.x, headCenter.y - center.y)
        val insideFov = distToCenter <= fovRadiusPx
        if (state.aimbotEnabled && state.fovCircleEnabled && insideFov && distToCenter < bestDistance) {
          bestDistance = distToCenter
          lockedTargetCenter = headCenter
        }

        // Draw target tactical silhouette (always visible as simulated game actor)
        drawSimulatedActorSilhouette(
          center = Offset(tx, ty),
          boxW = boxW,
          boxH = boxH,
          highlighted = state.espBoxEnabled,
        )

        // Draw ESP Box, Snaplines & Player Info when toggled ON
        if (state.espBoxEnabled) {
          val boxColor = if (insideFov && state.aimbotEnabled) ElectricCyan else NeonCrimson

          if (state.espSnaplinesEnabled) {
            drawLine(
              color = boxColor.copy(alpha = 0.48f),
              start = Offset(w / 2f, 72.dp.toPx()),
              end = Offset(tx, topLeft.y),
              strokeWidth = 1.2.dp.toPx(),
            )
          }

          drawEspCornerBox(
            topLeft = topLeft,
            boxSize = Size(boxW, boxH),
            color = boxColor,
          )

          // Head hitbox dot
          drawCircle(
            color = ElectricCyan,
            radius = 3.5.dp.toPx(),
            center = headCenter,
          )

          // HP Bar beside left edge
          val hpRatio = target.hp / 100f
          val hpColor =
            when {
              target.hp >= 65 -> MatrixGreen
              target.hp >= 35 -> AmberAlert
              else -> NeonCrimson
            }
          val barWidth = 4.dp.toPx()
          val barX = topLeft.x - 8.dp.toPx()
          drawRoundRect(
            color = VoidBlack.copy(alpha = 0.85f),
            topLeft = Offset(barX, topLeft.y),
            size = Size(barWidth, boxH),
            cornerRadius = CornerRadius(2.dp.toPx()),
          )
          val fillH = boxH * hpRatio
          drawRoundRect(
            color = hpColor,
            topLeft = Offset(barX, topLeft.y + (boxH - fillH)),
            size = Size(barWidth, fillH),
            cornerRadius = CornerRadius(2.dp.toPx()),
          )

          // Player Tag & Info Pill
          val infoText = "${target.tag} [${target.distanceMeters}m] ${target.hp}HP"
          val measured =
            textMeasurer.measure(
              text = infoText,
              style =
                TextStyle(
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 10.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = TextPrimary,
                ),
            )
          val pillW = measured.size.width + 10.dp.toPx()
          val pillH = measured.size.height + 4.dp.toPx()
          val pillLeft = (tx - pillW / 2f).coerceIn(8f, w - pillW - 8f)
          val pillTop = (topLeft.y - pillH - 6.dp.toPx()).coerceAtLeast(60.dp.toPx())

          drawRoundRect(
            color = VoidBlack.copy(alpha = 0.82f),
            topLeft = Offset(pillLeft, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(4.dp.toPx()),
          )
          drawRoundRect(
            color = boxColor.copy(alpha = 0.7f),
            topLeft = Offset(pillLeft, pillTop),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(4.dp.toPx()),
            style = Stroke(width = 1.dp.toPx()),
          )
          drawText(
            textLayoutResult = measured,
            topLeft = Offset(pillLeft + 5.dp.toPx(), pillTop + 2.dp.toPx()),
          )
        }
      }

      // Draw Aimbot FOV Circle
      if (state.fovCircleEnabled) {
        val fovActiveColor =
          if (lockedTargetCenter != null && state.aimbotEnabled) NeonCrimson else ElectricCyan

        drawCircle(
          color = fovActiveColor.copy(alpha = 0.12f),
          radius = fovRadiusPx,
          center = center,
        )
        drawCircle(
          color = fovActiveColor.copy(alpha = 0.85f),
          radius = fovRadiusPx,
          center = center,
          style =
            Stroke(
              width = 1.6.dp.toPx(),
              pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), simTimeSec * 40f),
            ),
        )
        drawCircle(
          color = fovActiveColor.copy(alpha = 0.35f),
          radius = (fovRadiusPx - 4.dp.toPx()).coerceAtLeast(10f),
          center = center,
          style = Stroke(width = 0.8.dp.toPx()),
        )
      }

      // Draw Magnetic Aim-Lock Line if target inside FOV
      if (lockedTargetCenter != null && state.aimbotEnabled) {
        val lockPt = lockedTargetCenter!!
        drawLine(
          brush = Brush.linearGradient(listOf(ElectricCyan, NeonCrimson), center, lockPt),
          start = center,
          end = lockPt,
          strokeWidth = 1.8.dp.toPx(),
        )
        drawCircle(
          color = NeonCrimson,
          radius = 7.dp.toPx(),
          center = lockPt,
          style = Stroke(width = 1.5.dp.toPx()),
        )
      }

      // Draw Custom Pro Crosshair
      if (state.proCrosshairEnabled) {
        drawProCrosshair(center = center, style = state.crosshairStyle)
      }
    }

    // Top 120 FPS & Ping Telemetry HUD Bar
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Live FPS & Ping Telemetry Pill
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = PanelGlass,
        border =
          BorderStroke(
            1.dp,
            if (state.fpsBoosterEnabled) MatrixGreen.copy(alpha = 0.7f) else PanelBorder,
          ),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Speed,
            contentDescription = stringResource(R.string.cd_fps_hud),
            tint = if (state.fpsBoosterEnabled) MatrixGreen else AmberAlert,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "${state.currentFps} FPS",
            style = MaterialTheme.typography.labelMedium,
            color = if (state.fpsBoosterEnabled) MatrixGreen else TextPrimary,
            fontWeight = FontWeight.Bold,
          )
          Box(
            modifier = Modifier.size(4.dp).background(PanelBorder, CircleShape)
          )
          Text(
            text = "${state.currentPingMs} ms",
            style = MaterialTheme.typography.labelMedium,
            color = if (state.antiLagEnabled || state.fpsBoosterEnabled) ElectricCyan else AmberAlert,
          )
          if (state.fpsBoosterEnabled) {
            Surface(
              shape = RoundedCornerShape(4.dp),
              color = MatrixGreen.copy(alpha = 0.16f),
            ) {
              Text(
                text = "120Hz BOOST",
                style = MaterialTheme.typography.labelSmall,
                color = MatrixGreen,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              )
            }
          }
        }
      }

      // Quick Actions: Switch to Single-File HTML5 Preview, Export .HTML, or Lock
      Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          onClick = onSwitchHtml5,
          modifier = Modifier.testTag("html5_mode_button"),
          shape = RoundedCornerShape(10.dp),
          color = PanelGlass,
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Code,
              contentDescription = stringResource(R.string.cd_html5_mode),
              tint = ElectricCyan,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "HTML5",
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = PanelGlass,
          border = BorderStroke(1.dp, PanelBorder),
        ) {
          Row {
            IconButton(
              onClick = onExportHtml,
              modifier = Modifier.size(40.dp).testTag("export_html_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Download,
                contentDescription = stringResource(R.string.cd_export_html),
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
              )
            }
            IconButton(
              onClick = onLockSession,
              modifier = Modifier.size(40.dp).testTag("lock_session_button"),
            ) {
              Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = stringResource(R.string.cd_lock_session),
                tint = NeonCrimson,
                modifier = Modifier.size(18.dp),
              )
            }
          }
        }
      }
    }

    // Subtle Simulation Watermark in bottom-left
    Column(
      modifier =
        Modifier.align(Alignment.BottomStart)
          .padding(start = 14.dp, bottom = 22.dp)
    ) {
      Text(
        text = "SIMULATED TACTICAL ARENA // VISUAL SANDBOX",
        style = MaterialTheme.typography.labelSmall,
        color = TextSecondary.copy(alpha = 0.45f),
      )
      if (state.aimbotEnabled) {
        Text(
          text = "AIM SMOOTH: ${(state.aimbotSmoothness * 100).roundToInt()}%  |  FOV: ${state.fovRadiusDp.roundToInt()}dp",
          style = MaterialTheme.typography.labelSmall,
          color = ElectricCyan.copy(alpha = 0.65f),
        )
      }
    }
  }
}

private fun DrawScope.drawSimulatedActorSilhouette(
  center: Offset,
  boxW: Float,
  boxH: Float,
  highlighted: Boolean,
) {
  val bodyColor = if (highlighted) Color(0xFF283450) else Color(0xFF1A2236)
  val rimColor = if (highlighted) ElectricCyan.copy(alpha = 0.45f) else PanelBorder.copy(alpha = 0.5f)
  val headRadius = boxW * 0.22f
  val headCenter = Offset(center.x, center.y - boxH * 0.30f)

  drawCircle(color = bodyColor, radius = headRadius, center = headCenter)
  drawCircle(
    color = rimColor,
    radius = headRadius,
    center = headCenter,
    style = Stroke(width = 1.2.dp.toPx()),
  )

  val torsoTop = headCenter.y + headRadius + 3.dp.toPx()
  val torsoW = boxW * 0.56f
  val torsoH = boxH * 0.36f
  drawRoundRect(
    color = bodyColor,
    topLeft = Offset(center.x - torsoW / 2f, torsoTop),
    size = Size(torsoW, torsoH),
    cornerRadius = CornerRadius(6.dp.toPx()),
  )
  drawRoundRect(
    color = rimColor,
    topLeft = Offset(center.x - torsoW / 2f, torsoTop),
    size = Size(torsoW, torsoH),
    cornerRadius = CornerRadius(6.dp.toPx()),
    style = Stroke(width = 1.2.dp.toPx()),
  )

  // Legs
  val legTop = torsoTop + torsoH + 2.dp.toPx()
  val legH = boxH * 0.24f
  val legW = torsoW * 0.34f
  drawRoundRect(
    color = bodyColor,
    topLeft = Offset(center.x - torsoW * 0.42f, legTop),
    size = Size(legW, legH),
    cornerRadius = CornerRadius(3.dp.toPx()),
  )
  drawRoundRect(
    color = bodyColor,
    topLeft = Offset(center.x + torsoW * 0.42f - legW, legTop),
    size = Size(legW, legH),
    cornerRadius = CornerRadius(3.dp.toPx()),
  )
}

private fun DrawScope.drawEspCornerBox(
  topLeft: Offset,
  boxSize: Size,
  color: Color,
) {
  val strokeW = 2.dp.toPx()
  val cornerLen = boxSize.width * 0.28f
  val r = topLeft.x + boxSize.width
  val b = topLeft.y + boxSize.height

  // Subtle fill
  drawRect(color = color.copy(alpha = 0.08f), topLeft = topLeft, size = boxSize)

  // Top-left
  drawLine(color, topLeft, Offset(topLeft.x + cornerLen, topLeft.y), strokeW)
  drawLine(color, topLeft, Offset(topLeft.x, topLeft.y + cornerLen), strokeW)
  // Top-right
  drawLine(color, Offset(r, topLeft.y), Offset(r - cornerLen, topLeft.y), strokeW)
  drawLine(color, Offset(r, topLeft.y), Offset(r, topLeft.y + cornerLen), strokeW)
  // Bottom-left
  drawLine(color, Offset(topLeft.x, b), Offset(topLeft.x + cornerLen, b), strokeW)
  drawLine(color, Offset(topLeft.x, b), Offset(topLeft.x, b - cornerLen), strokeW)
  // Bottom-right
  drawLine(color, Offset(r, b), Offset(r - cornerLen, b), strokeW)
  drawLine(color, Offset(r, b), Offset(r, b - cornerLen), strokeW)
}

private fun DrawScope.drawProCrosshair(center: Offset, style: CrosshairStyle) {
  val gap = 5.dp.toPx()
  val arm = 11.dp.toPx()
  val stroke = 2.dp.toPx()

  when (style) {
    CrosshairStyle.TACTICAL -> {
      // Dark outline for contrast
      val outline = 3.6.dp.toPx()
      drawLine(VoidBlack, Offset(center.x - gap - arm, center.y), Offset(center.x - gap, center.y), outline)
      drawLine(VoidBlack, Offset(center.x + gap, center.y), Offset(center.x + gap + arm, center.y), outline)
      drawLine(VoidBlack, Offset(center.x, center.y + gap), Offset(center.x, center.y + gap + arm), outline)

      drawLine(ElectricCyan, Offset(center.x - gap - arm, center.y), Offset(center.x - gap, center.y), stroke)
      drawLine(ElectricCyan, Offset(center.x + gap, center.y), Offset(center.x + gap + arm, center.y), stroke)
      drawLine(ElectricCyan, Offset(center.x, center.y + gap), Offset(center.x, center.y + gap + arm), stroke)
      drawCircle(color = NeonCrimson, radius = 2.4.dp.toPx(), center = center)
    }

    CrosshairStyle.DIAMOND -> {
      val d = 12.dp.toPx()
      val path =
        Path().apply {
          moveTo(center.x, center.y - d)
          lineTo(center.x + d, center.y)
          lineTo(center.x, center.y + d)
          lineTo(center.x - d, center.y)
          close()
        }
      drawPath(path, color = ElectricCyan, style = Stroke(width = 1.8.dp.toPx()))
      drawCircle(color = NeonCrimson, radius = 2.6.dp.toPx(), center = center)
    }

    CrosshairStyle.PRECISION_DOT -> {
      drawCircle(
        color = ElectricCyan.copy(alpha = 0.45f),
        radius = 8.dp.toPx(),
        center = center,
        style = Stroke(width = 1.4.dp.toPx()),
      )
      drawCircle(color = VoidBlack, radius = 3.8.dp.toPx(), center = center)
      drawCircle(color = NeonCrimson, radius = 2.6.dp.toPx(), center = center)
    }
  }
}
