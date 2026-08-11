package com.example.chillflow.ui.audio

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.util.Locale
import com.example.chillflow.audio.BgmId
import com.example.chillflow.audio.LocalAudioManager
import com.example.chillflow.ui.theme.ChillFlowTheme
import com.example.chillflow.ui.theme.ThemePreset

@Composable
fun AudioSettingsPanel(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    currentTheme: ThemePreset = ThemePreset.Vaporwave
) {
    val audioManager = LocalAudioManager.current
    
    AnimatedVisibility(
        visible = isVisible,
        enter = slideInHorizontally(initialOffsetX = { it }),
        exit = slideOutHorizontally(targetOffsetX = { it }),
        modifier = modifier.fillMaxHeight()
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxHeight(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
            tonalElevation = 8.dp,
            shape = RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Audio Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = currentTheme.particleColors.first()
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Mute Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (audioManager.isMuted) "Muted" else "Sound On",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Switch(
                        checked = !audioManager.isMuted,
                        onCheckedChange = { audioManager.toggleMute() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = currentTheme.particleColors.first(),
                            checkedTrackColor = currentTheme.particleColors.first().copy(alpha = 0.5f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // BGM Track Selector
                Text(
                    text = "Background Music",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BgmId.entries.filter { it != BgmId.NONE }.forEach { bgm ->
                        val isSelected = audioManager.currentBgm == bgm
                        FilterChip(
                            selected = isSelected,
                            onClick = { audioManager.playBgm(bgm) },
                            label = { 
                                Text(
                                    bgm.name.lowercase(Locale.ROOT)
                                        .replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                                ) 
                            },
                            leadingIcon = if (isSelected) {
                                { Icon(Icons.Rounded.MusicNote, modifier = Modifier.size(18.dp), contentDescription = null) }
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = currentTheme.particleColors.first().copy(alpha = 0.2f),
                                selectedLabelColor = currentTheme.particleColors.first()
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Volume Sliders
                VolumeSlider(
                    label = "BGM Volume",
                    value = audioManager.bgmVolume,
                    onValueChange = { audioManager.updateBgmVolume(it) },
                    icon = Icons.Rounded.MusicNote,
                    accentColor = currentTheme.particleColors.first()
                )

                Spacer(modifier = Modifier.height(24.dp))

                VolumeSlider(
                    label = "SFX Volume",
                    value = audioManager.sfxVolume,
                    onValueChange = { audioManager.updateSfxVolume(it) },
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    accentColor = currentTheme.particleColors.first()
                )

                Spacer(modifier = Modifier.weight(1f))
                
                Text(
                    text = "ChillFlow v1.0",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun VolumeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = accentColor
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = accentColor
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = accentColor.copy(alpha = 0.2f)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AudioSettingsPanelPreview() {
    ChillFlowTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            AudioSettingsPanel(
                isVisible = true,
                onDismiss = {},
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}
