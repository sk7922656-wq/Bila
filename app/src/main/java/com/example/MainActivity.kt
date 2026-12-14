package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.FloatingModMenuOverlay
import com.example.ui.Html5SimulatorScreen
import com.example.ui.ModMenuViewModel
import com.example.ui.TacticalArenaOverlay
import com.example.ui.VipLoginScreen
import com.example.ui.theme.CyberHudTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      CyberHudTheme {
        CyberHudApp()
      }
    }
  }
}

@Composable
fun CyberHudApp(viewModel: ModMenuViewModel = viewModel()) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val exportHtmlLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
      if (uri != null) {
        try {
          val htmlText =
            context.assets.open("cyberhud_simulator.html").bufferedReader().use { it.readText() }
          context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(htmlText.toByteArray(Charsets.UTF_8))
          }
          Toast.makeText(context, "Saved cyberhud_simulator.html", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
          Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
      }
    }

  val copyHtmlToClipboard: () -> Unit = {
    val htmlText =
      context.assets.open("cyberhud_simulator.html").bufferedReader().use { it.readText() }
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("cyberhud_simulator.html", htmlText))
    Toast.makeText(context, "Copied standalone HTML5 code to clipboard", Toast.LENGTH_SHORT).show()
  }

  BackHandler(enabled = state.showHtml5Mode || (state.isUnlocked && state.isMenuExpanded)) {
    when {
      state.showHtml5Mode -> viewModel.toggleHtml5Mode(false)
      state.isUnlocked && state.isMenuExpanded -> viewModel.setMenuExpanded(false)
    }
  }

  Crossfade(
    targetState =
      when {
        !state.isUnlocked -> "LOGIN"
        state.showHtml5Mode -> "HTML5"
        else -> "ARENA"
      },
    animationSpec = tween(250),
    label = "root_screen_transition",
  ) { screen ->
    when (screen) {
      "LOGIN" -> {
        VipLoginScreen(
          state = state,
          onKeyChanged = viewModel::onActivationKeyChanged,
          onGetKeyClick = viewModel::generateVipKey,
          onVerifyClick = viewModel::verifyAndUnlock,
        )
      }

      "HTML5" -> {
        Html5SimulatorScreen(
          onBackToNative = { viewModel.toggleHtml5Mode(false) },
          onCopyHtml = copyHtmlToClipboard,
          onSaveHtmlFile = { exportHtmlLauncher.launch("cyberhud_simulator.html") },
        )
      }

      else -> {
        Box(modifier = Modifier.fillMaxSize()) {
          TacticalArenaOverlay(
            state = state,
            onSwitchHtml5 = { viewModel.toggleHtml5Mode(true) },
            onExportHtml = { exportHtmlLauncher.launch("cyberhud_simulator.html") },
            onLockSession = viewModel::lockSession,
          )
          FloatingModMenuOverlay(
            state = state,
            onToggleExpand = viewModel::toggleMenuExpanded,
            onSelectTab = viewModel::selectTab,
            onToggleEspBox = viewModel::toggleEspBox,
            onToggleEspSnaplines = viewModel::toggleEspSnaplines,
            onToggleAimbot = viewModel::toggleAimbot,
            onSmoothnessChange = viewModel::setAimbotSmoothness,
            onToggleFovCircle = viewModel::toggleFovCircle,
            onFovRadiusChange = viewModel::setFovRadius,
            onToggleProCrosshair = viewModel::toggleProCrosshair,
            onSelectCrosshairStyle = viewModel::selectCrosshairStyle,
            onToggleFpsBooster = viewModel::toggleFpsBooster,
            onToggleAntiLag = viewModel::toggleAntiLag,
            onInjectPythonBypass = viewModel::runPythonBypassInjection,
          )
        }
      }
    }
  }
}
