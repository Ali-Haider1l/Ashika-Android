package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChannelEntity
import com.example.ui.AshikaUiState

private enum class SportsFilter(val label: String) {
    ALL("All"), CRICKET("Cricket"), FOOTBALL("Football"), OTHER("Other sports")
}

@Composable
fun SportsHubScreen(
    uiState: AshikaUiState,
    onPlayChannel: (ChannelEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selected by remember { mutableStateOf(SportsFilter.ALL) }
    val sportsChannels = remember(uiState.allChannels, selected) {
        val candidates = uiState.allChannels.filter { channel ->
            val text = "${channel.name} ${channel.groupTitle}".lowercase()
            text.contains("sport") || text.contains("cricket") ||
                text.contains("football") || text.contains("soccer") ||
                text.contains("espn") || text.contains("ten sports") ||
                text.contains("star sports") || text.contains("willow") ||
                text.contains("bein") || text.contains("sony sports")
        }
        when (selected) {
            SportsFilter.ALL -> candidates
            SportsFilter.CRICKET -> candidates.filter {
                "${it.name} ${it.groupTitle}".contains(Regex("cricket|star sports|willow|ten sports|sony sports", RegexOption.IGNORE_CASE))
            }
            SportsFilter.FOOTBALL -> candidates.filter {
                "${it.name} ${it.groupTitle}".contains(Regex("football|soccer|bein|espn", RegexOption.IGNORE_CASE))
            }
            SportsFilter.OTHER -> candidates.filterNot {
                "${it.name} ${it.groupTitle}".contains(Regex("cricket|star sports|willow|ten sports|sony sports|football|soccer|bein|espn", RegexOption.IGNORE_CASE))
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Sports Hub", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "Find sports channels in your saved playlists. Only streams supplied by your playlist providers are shown.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SportsFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selected == filter,
                        onClick = { selected = filter },
                        label = { Text(filter.label) }
                    )
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.LiveTv, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Available sports channels", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text(sportsChannels.size.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            }
        }
        if (sportsChannels.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("No matching sports channels", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Add or refresh an authorized M3U playlist to populate this section. Ashika does not bundle paid broadcaster streams.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(sportsChannels, key = { it.url }) { channel ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onPlayChannel(channel) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if ("${channel.name} ${channel.groupTitle}".contains(Regex("cricket|star sports|willow", RegexOption.IGNORE_CASE))) Icons.Rounded.SportsCricket else Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(channel.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(channel.groupTitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("PLAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (uiState.matches.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("Saved match board", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "These are locally saved match notes/scores, not a verified live-score feed.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(uiState.matches, key = { it.id }) { match ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(match.teams, fontWeight = FontWeight.SemiBold)
                        Text(match.score.ifBlank { "Score not entered" }, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(match.matchTime, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
