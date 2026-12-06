package `in`.satishyadav.vatavaranam.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.satishyadav.vatavaranam.BuildConfig

private const val DEVELOPER_ATTRIBUTION =
    "This Free Application is Created by Satish Yadav, A Computer Science Engineer with Engineering and Master's Degrees in Computer Science Engineering and Information Technology and various Global Tech Certifications like A+, N+, Linux+, CCNA, JS, CSS, C++, Python, SEO, AI/ML, AI Development, AI Tools, etc. Professionally, a Software Development Engineer and A Creative Freelancer with around 14+ years of experience in Tech Fields like Hardware Administration, Advanced Network Engineering, Web Development, Software Development, Cloud Infrastructure and AI/ML, and have worked with different startups and various global brand names like Taboola and MSN."

@Composable
fun AboutDialog(
    onDismiss: () -> Unit,
    versionName: String = BuildConfig.VERSION_NAME
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Vātāvaraṇam",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Version $versionName",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDone,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "100% standalone & serverless architecture: connects directly from your device to Open-Meteo HTTPS APIs with local Room caching and DataStore preferences—no middleman servers, accounts, or telemetry.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Text(
                    text = DEVELOPER_ATTRIBUTION,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

                Text(
                    text = "Connect with Satish Yadav",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AboutActionRow(
                        icon = Icons.Rounded.Email,
                        label = "Email",
                        value = "hello@satishyadav.in",
                        onClick = {
                            launchIntent(
                                context = context,
                                intent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:hello@satishyadav.in")
                                }
                            )
                        }
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Language,
                        label = "Website",
                        value = "https://www.satishyadav.in",
                        onClick = {
                            launchIntent(
                                context = context,
                                intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.satishyadav.in")
                                )
                            )
                        }
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Phone,
                        label = "Phone",
                        value = "+91-973-833-0729",
                        onClick = {
                            launchIntent(
                                context = context,
                                intent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:+919738330729")
                                )
                            )
                        }
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Chat,
                        label = "WhatsApp",
                        value = "+91-973-833-0729",
                        onClick = {
                            launchIntent(
                                context = context,
                                intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://wa.me/919738330729")
                                )
                            )
                        }
                    )
                    AboutActionRow(
                        icon = Icons.Rounded.Work,
                        label = "LinkedIn",
                        value = "linkedin.com/in/satish-yadav-69133317a",
                        onClick = {
                            launchIntent(
                                context = context,
                                intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.linkedin.com/in/satish-yadav-69133317a/")
                                )
                            )
                        }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun AboutActionRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = "Open $label",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

private fun launchIntent(context: Context, intent: Intent) {
    runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
