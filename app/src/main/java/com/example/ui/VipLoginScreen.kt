package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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

@Composable
fun VipLoginScreen(
  state: ModMenuUiState,
  onKeyChanged: (String) -> Unit,
  onGetKeyClick: () -> Unit,
  onVerifyClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val infiniteTransition = rememberInfiniteTransition(label = "login_pulse")
  val scanOffset by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "scan_line",
    )

  Box(modifier = modifier.fillMaxSize().background(VoidBlack)) {
    // Cyber background grid and radial glow
    Canvas(modifier = Modifier.fillMaxSize()) {
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(ElectricCyan.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.2f, size.height * 0.18f),
            radius = size.maxDimension * 0.6f,
          )
      )
      drawRect(
        brush =
          Brush.radialGradient(
            colors = listOf(NeonCrimson.copy(alpha = 0.16f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.82f),
            radius = size.maxDimension * 0.65f,
          )
      )

      val step = 44.dp.toPx()
      var x = 0f
      while (x < size.width) {
        drawLine(
          color = PanelBorder.copy(alpha = 0.3f),
          start = Offset(x, 0f),
          end = Offset(x, size.height),
          strokeWidth = 1f,
        )
        x += step
      }
      var y = 0f
      while (y < size.height) {
        drawLine(
          color = PanelBorder.copy(alpha = 0.3f),
          start = Offset(0f, y),
          end = Offset(size.width, y),
          strokeWidth = 1f,
        )
        y += step
      }

      val scanY = size.height * scanOffset
      drawLine(
        brush =
          Brush.horizontalGradient(
            colors = listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.45f), Color.Transparent)
          ),
        start = Offset(0f, scanY),
        end = Offset(size.width, scanY),
        strokeWidth = 2.dp.toPx(),
      )
    }

    Column(
      modifier =
        Modifier.fillMaxSize()
          .safeDrawingPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      Surface(
        modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
        shape = RoundedCornerShape(20.dp),
        color = PanelGlass,
        border =
          BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(listOf(ElectricCyan, PanelBorder, NeonCrimson)),
          ),
      ) {
        Column(
          modifier = Modifier.padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          // Emblem Badge
          Box(
            modifier =
              Modifier.size(68.dp)
                .clip(CircleShape)
                .background(
                  Brush.radialGradient(listOf(NeonCrimsonDim, PanelCard))
                )
                .border(1.5.dp, ElectricCyan.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Filled.Security,
              contentDescription = stringResource(R.string.cd_vip_emblem),
              tint = ElectricCyan,
              modifier = Modifier.size(34.dp),
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Text(
            text = stringResource(R.string.login_title),
            style = MaterialTheme.typography.headlineSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = stringResource(R.string.login_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center,
          )

          Spacer(modifier = Modifier.height(16.dp))

          // System metadata chips
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
          ) {
            CyberSpecChip(label = "ABI: arm64-v8a", accent = ElectricCyan)
            CyberSpecChip(label = "VIP GATE", accent = NeonCrimson)
            CyberSpecChip(label = "SANDBOX", accent = MatrixGreen)
          }

          Spacer(modifier = Modifier.height(22.dp))

          OutlinedTextField(
            value = state.activationKeyInput,
            onValueChange = onKeyChanged,
            modifier = Modifier.fillMaxWidth().testTag("activation_key_input"),
            label = {
              Text(
                text = stringResource(R.string.activation_key_label),
                style = MaterialTheme.typography.labelMedium,
              )
            },
            placeholder = {
              Text(
                text = "VIP-CYBER-XXXX-XXXX-ARM64",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                color = TextDim,
              )
            },
            leadingIcon = {
              Icon(
                imageVector = Icons.Filled.VpnKey,
                contentDescription = stringResource(R.string.cd_key_icon),
                tint = ElectricCyan,
              )
            },
            singleLine = true,
            textStyle =
              MaterialTheme.typography.labelMedium.copy(
                color = TextPrimary,
                fontSize = 13.sp,
                letterSpacing = 0.8.sp,
              ),
            isError = state.keyError != null,
            shape = RoundedCornerShape(12.dp),
            colors =
              OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricCyan,
                unfocusedBorderColor = PanelBorder,
                errorBorderColor = NeonCrimson,
                focusedLabelColor = ElectricCyan,
                unfocusedLabelColor = TextSecondary,
                cursorColor = ElectricCyan,
                focusedContainerColor = PanelCard.copy(alpha = 0.8f),
                unfocusedContainerColor = PanelCard.copy(alpha = 0.6f),
              ),
          )

          AnimatedVisibility(visible = state.keyError != null) {
            Text(
              text = state.keyError.orEmpty(),
              color = NeonCrimson,
              style = MaterialTheme.typography.labelSmall,
              modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            )
          }

          Spacer(modifier = Modifier.height(16.dp))

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedButton(
              onClick = onGetKeyClick,
              modifier = Modifier.weight(0.95f).height(50.dp).testTag("get_key_button"),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.2.dp, ElectricCyan),
              colors =
                ButtonDefaults.outlinedButtonColors(
                  containerColor = ElectricCyanDim,
                  contentColor = ElectricCyan,
                ),
            ) {
              Icon(
                imageVector = Icons.Filled.Key,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.get_key_button),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
              )
            }

            Button(
              onClick = onVerifyClick,
              enabled = !state.isVerifyingKey,
              modifier = Modifier.weight(1.25f).height(50.dp).testTag("verify_unlock_button"),
              shape = RoundedCornerShape(12.dp),
              colors =
                ButtonDefaults.buttonColors(
                  containerColor = NeonCrimson,
                  contentColor = TextPrimary,
                ),
            ) {
              if (state.isVerifyingKey) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  color = TextPrimary,
                  strokeWidth = 2.dp,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = stringResource(R.string.verifying_label),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
              } else {
                Icon(
                  imageVector = Icons.Filled.LockOpen,
                  contentDescription = null,
                  modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = stringResource(R.string.unlock_button),
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
            }
          }

          Spacer(modifier = Modifier.height(18.dp))

          Text(
            text = stringResource(R.string.login_footer_note),
            style = MaterialTheme.typography.labelSmall,
            color = TextDim,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun CyberSpecChip(label: String, accent: Color) {
  Surface(
    shape = RoundedCornerShape(6.dp),
    color = accent.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
  ) {
    Text(
      text = label,
      color = accent,
      style = MaterialTheme.typography.labelSmall,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
