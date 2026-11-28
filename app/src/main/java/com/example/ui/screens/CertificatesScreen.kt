package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.CertificateGenerator
import com.example.model.TestRecord
import com.example.model.UserProfile
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.NovaCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.SpaceGroteskFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CertificatesScreen(
    profile: UserProfile,
    records: List<TestRecord>,
    onGoSpeedTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nova = LocalTypeNovaColors.current
    val context = LocalContext.current
    val eligibleRecords = remember(records) {
        records.filter { CertificateGenerator.isEligible(it) }
    }
    var selectedRecord by remember(eligibleRecords) {
        mutableStateOf(eligibleRecords.firstOrNull())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("certificates_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Practice Certificates",
                subtitle = "Unlocked when you complete a test with ${CertificateGenerator.MIN_ACCURACY_PERCENT.toInt()}%+ accuracy"
            )
        }

        if (eligibleRecords.isEmpty() || selectedRecord == null) {
            item {
                EmptyStatePanel(
                    icon = Icons.Rounded.Verified,
                    title = "No Eligible Certificate Yet",
                    message = "Complete any Speed Test, Word Test, or Code Typing session with at least ${CertificateGenerator.MIN_ACCURACY_PERCENT.toInt()}% accuracy to generate your TypeNova Practice Certificate.",
                    action = {
                        Button(
                            onClick = onGoSpeedTest,
                            modifier = Modifier.testTag("cert_go_test_btn")
                        ) {
                            Text("Take Speed Test")
                        }
                    }
                )
            }
        } else {
            val active = selectedRecord!!
            val dateStr = SimpleDateFormat("MMMM dd, yyyy", Locale.US).format(Date(active.timestampMillis))

            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("certificate_preview_card"),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF070B18),
                    border = BorderStroke(2.dp, nova.neonCyan)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF132245), Color(0xFF070B18))
                                )
                            )
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cert_crest),
                            contentDescription = "TypeNova certificate crest",
                            modifier = Modifier
                                .size(78.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "TYPENOVA PRACTICE CERTIFICATE",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = nova.neonCyan,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Awarded to",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF94A3B8)
                        )
                        Text(
                            text = profile.username,
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${active.mode} (${active.subMode})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFFE2E8F0)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${active.netWpm} Net WPM  •  ${active.accuracy.roundToInt()}% Accuracy  •  ${active.durationSeconds}s",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = nova.success,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Issued $dateStr",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0x22F59E0B)
                        ) {
                            Text(
                                text = CertificateGenerator.DISCLAIMER_TEXT,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = nova.warning,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        CertificateGenerator.printOrSavePdf(
                            context = context,
                            username = profile.username,
                            record = active
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cert_print_pdf_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = nova.neonCyan,
                        contentColor = Color(0xFF041019)
                    )
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Print / Save Local PDF Certificate", fontWeight = FontWeight.Bold)
                }
            }

            item {
                SectionHeader(
                    title = "Eligible Verified Runs (${eligibleRecords.size})",
                    subtitle = "Tap a run to preview or print its certificate"
                )
            }

            items(eligibleRecords, key = { it.id }) { rec ->
                NovaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedRecord = rec },
                    borderColor = if (rec.id == active.id) nova.neonCyan else nova.cardBorder
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${rec.mode} • ${rec.subMode}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.US)
                                    .format(Date(rec.timestampMillis)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = nova.textMuted
                            )
                        }
                        Text(
                            text = "${rec.netWpm} WPM • ${rec.accuracy.roundToInt()}%",
                            fontFamily = SpaceGroteskFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = nova.success
                        )
                    }
                }
            }
        }
    }
}
