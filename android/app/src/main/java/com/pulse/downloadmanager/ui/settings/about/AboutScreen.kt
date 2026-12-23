package com.pulse.downloadmanager.ui.settings.about

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pulse.downloadmanager.R
import com.pulse.downloadmanager.ui.components.PulseScreenHeader
import com.pulse.downloadmanager.ui.settings.SettingsGroup

@Composable
fun AboutScreen(
    viewModel: AboutViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PulseScreenHeader(
            title = stringResource(R.string.about_project),
            onBack = onBack
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.pulse_logo),
                contentDescription = "Pulse",
                modifier = Modifier.size(88.dp)
            )
            Text("Pulse Download Manager", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "${stringResource(R.string.app_version)} ${viewModel.currentVersion}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                stringResource(R.string.about_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SettingsGroup(stringResource(R.string.about_features)) {
            val features = listOf(
                stringResource(R.string.nav_downloads),
                stringResource(R.string.nav_video),
                stringResource(R.string.torrent_title),
                stringResource(R.string.ftp_title),
                stringResource(R.string.manhwa_title),
                stringResource(R.string.podcasts_title),
                stringResource(R.string.nyaa_title)
            )
            features.forEach { feature ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Text(feature, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        SettingsGroup(stringResource(R.string.about_project)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/TheGreatAzizi/Pulse-Download-Manager"))
                        )
                    } catch (_: Exception) {
                    }
                }) { Text(stringResource(R.string.about_github)) }
                OutlinedButton(onClick = {
                    try {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://github.com/TheGreatAzizi/Pulse-Download-Manager/releases"))
                        )
                    } catch (_: Exception) {
                    }
                }) { Text(stringResource(R.string.about_releases)) }
            }
            Text(
                stringResource(R.string.about_license),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SettingsGroup(stringResource(R.string.about_donations)) {
            Text(
                stringResource(R.string.about_donations_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            donationWallets.forEach { (label, address) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = {
                            clipboard.setText(AnnotatedString(address))
                            Toast.makeText(context, R.string.about_copied, Toast.LENGTH_SHORT).show()
                        }) {
                            Text(stringResource(R.string.about_copy))
                        }
                    }
                    Text(
                        address,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Left
                    )
                }
            }
            TextButton(onClick = {
                try {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            android.net.Uri.parse("https://daramet.com/AziziWarmCorner")
                        )
                    )
                } catch (_: Exception) {
                }
            }) {
                Text(stringResource(R.string.about_daramet))
            }
        }
    }
}

private val donationWallets = listOf(
    "USDT · BEP20 (BNB Chain)" to "0x026aa48a8464424949e6AcAe52DE78DFb83203E4",
    "USDT · Polygon PoS" to "0x026aa48a8464424949e6AcAe52DE78DFb83203E4",
    "TON" to "UQD_LJ0950yxxtmbnRyktCIIspWJOHvXvTU9VPX4EwAm03qa",
    "TRX · Tron" to "TXFe5kA7k4nAzf5FPUhZsDsdarJx639Rj2"
)