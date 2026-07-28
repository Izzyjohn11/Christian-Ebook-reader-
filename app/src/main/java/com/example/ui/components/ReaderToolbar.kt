package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NightReaderBg
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.SepiaBackground
import com.example.ui.viewmodel.ReaderTheme

@Composable
fun ReaderToolbar(
    currentTheme: ReaderTheme,
    currentFontSizeSp: Float,
    autoDetectScriptures: Boolean,
    onThemeSelected: (ReaderTheme) -> Unit,
    onFontSizeChanged: (Float) -> Unit,
    onToggleAutoDetectScriptures: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("reader_toolbar_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Theme selection
            Text(
                text = "Reader Theme",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Parchment
                ThemeOptionChip(
                    name = "Parchment",
                    bg = ParchmentLight,
                    textColor = Color(0xFF3E2723),
                    isSelected = currentTheme == ReaderTheme.PARCHMENT,
                    onClick = { onThemeSelected(ReaderTheme.PARCHMENT) },
                    testTag = "theme_parchment_button"
                )

                // Sepia
                ThemeOptionChip(
                    name = "Sepia",
                    bg = SepiaBackground,
                    textColor = Color(0xFF4A3B32),
                    isSelected = currentTheme == ReaderTheme.SEPIA,
                    onClick = { onThemeSelected(ReaderTheme.SEPIA) },
                    testTag = "theme_sepia_button"
                )

                // Night
                ThemeOptionChip(
                    name = "Night",
                    bg = NightReaderBg,
                    textColor = Color(0xFFE0E0E0),
                    isSelected = currentTheme == ReaderTheme.NIGHT,
                    onClick = { onThemeSelected(ReaderTheme.NIGHT) },
                    testTag = "theme_night_button"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Font size adjuster
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Text Size",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onFontSizeChanged(currentFontSizeSp - 2f) },
                        modifier = Modifier.testTag("decrease_font_size_button")
                    ) {
                        Icon(imageVector = Icons.Default.Remove, contentDescription = "Smaller text")
                    }

                    Text(
                        text = "${currentFontSizeSp.toInt()} sp",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    IconButton(
                        onClick = { onFontSizeChanged(currentFontSizeSp + 2f) },
                        modifier = Modifier.testTag("increase_font_size_button")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = "Larger text")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Auto-detect scripture toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = "Auto-Connect Scripture Links",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Switch(
                    checked = autoDetectScriptures,
                    onCheckedChange = { onToggleAutoDetectScriptures() },
                    modifier = Modifier.testTag("auto_scripture_toggle_switch")
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionChip(
    name: String,
    bg: Color,
    textColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}
