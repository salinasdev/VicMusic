package com.vicmusic.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private const val REPO = "https://github.com/salinasdev/VicMusic"

@Composable
internal fun AboutDialog(close: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    var error by remember { mutableStateOf(false) }
    fun open(url: String) {
        error = runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }.isFailure
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Acerca de VicMusic") },
        text = {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(painterResource(R.drawable.logo), "Logotipo de VicMusic", Modifier.size(76.dp))
                Text("VicMusic", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                if (version.isNotBlank()) Text("Versión $version", style = MaterialTheme.typography.labelLarge)
                Text("Tu música, a tu manera.", textAlign = TextAlign.Center)
                Text("Desarrollado por salinasdev", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Text("Repositorio oficial", style = MaterialTheme.typography.titleSmall)
                Text("github.com/salinasdev/VicMusic", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
                Button(onClick = { open(REPO) }, modifier = Modifier.fillMaxWidth()) { Text("Ver en GitHub") }
                OutlinedButton(onClick = { open("$REPO/releases") }, modifier = Modifier.fillMaxWidth()) { Text("Versiones y novedades") }
                OutlinedButton(onClick = { open("$REPO/issues") }, modifier = Modifier.fillMaxWidth()) { Text("Reportar un error") }
                if (error) Text("No se ha podido abrir el enlace.", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Cerrar") } }
    )
}
