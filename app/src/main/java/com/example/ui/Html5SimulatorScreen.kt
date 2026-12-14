package com.example.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCrimson
import com.example.ui.theme.PanelBorder
import com.example.ui.theme.PanelGlass
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.VoidBlack

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Html5SimulatorScreen(
  onBackToNative: () -> Unit,
  onCopyHtml: () -> Unit,
  onSaveHtmlFile: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val htmlSource =
    remember(context) {
      context.assets.open("cyberhud_simulator.html").bufferedReader().use { it.readText() }
    }

  Column(modifier = modifier.fillMaxSize().background(VoidBlack)) {
    // Top Toolbar for Single-File HTML5 Mode
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .background(PanelGlass)
          .statusBarsPadding()
          .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        onClick = onBackToNative,
        modifier = Modifier.testTag("back_to_native_button"),
        shape = RoundedCornerShape(10.dp),
        color = VoidBlack,
        border = BorderStroke(1.dp, NeonCrimson.copy(alpha = 0.7f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.cd_back_native),
            tint = NeonCrimson,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "NATIVE HUD",
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
          onClick = onCopyHtml,
          modifier = Modifier.testTag("copy_html_button"),
          shape = RoundedCornerShape(10.dp),
          color = VoidBlack,
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.ContentCopy,
              contentDescription = stringResource(R.string.cd_copy_html),
              tint = ElectricCyan,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "COPY HTML",
              style = MaterialTheme.typography.labelSmall,
              color = ElectricCyan,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        Surface(
          onClick = onSaveHtmlFile,
          modifier = Modifier.testTag("save_html_file_button"),
          shape = RoundedCornerShape(10.dp),
          color = VoidBlack,
          border = BorderStroke(1.dp, MatrixGreen.copy(alpha = 0.7f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Download,
              contentDescription = stringResource(R.string.cd_export_html),
              tint = MatrixGreen,
              modifier = Modifier.size(15.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
              text = "SAVE .HTML",
              style = MaterialTheme.typography.labelSmall,
              color = MatrixGreen,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    Box(modifier = Modifier.fillMaxSize().weight(1f).background(VoidBlack)) {
      AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
          WebView(ctx).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            setBackgroundColor(android.graphics.Color.BLACK)
            webViewClient = WebViewClient()
            loadDataWithBaseURL("https://cyberhud.local/", htmlSource, "text/html", "UTF-8", null)
          }
        },
      )
    }
  }
}
