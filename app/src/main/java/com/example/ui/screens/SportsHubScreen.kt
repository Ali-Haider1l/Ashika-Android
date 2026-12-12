package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ChannelEntity
import com.example.ui.AshikaUiState

private enum class SportsCategory(val label: String) {
    ALL("All"), CRICKET("Cricket"), FOOTBALL("Football"), OTHER("Other")
}

private enum class EventFilter(val label: String) {
    ALL("All"), LIVE("Live"), TODAY("Today's"), FINISHED("Finished")
}

private val SportsOrange = Color(0xFFFF762E)
private val SportsRed = Color(0xFFE74732)
private val SportsBackground = Color(0xFF090D14)
private val SportsPanel = Color(0xFF141B25)
private val SportsMuted = Color(0xFF9AA5B4)

@Composable
fun SportsHubScreen(
    uiState: AshikaUiState,
    onPlayChannel: (ChannelEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var category by remember { mutableStateOf(SportsCategory.ALL) }
    var eventFilter by remember { mutableStateOf(EventFilter.ALL) }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var showCopyright by remember { mutableStateOf(true) }\n    var showNotice by remember { mutableStateOf(false) }
    var showRefreshInfo by remember { mutableStateOf(false) }
    var bottomTab by remember { mutableStateOf(0) }

    val sportsChannels = remember(uiState.allChannels, category, query, favoritesOnly) {
        uiState.allChannels.filter { channel ->
            val text = "${channel.name} ${channel.groupTitle}".lowercase()
            val sportMatch = text.contains("sport") || text.contains("cricket") ||
                text.contains("football") || text.contains("soccer") || text.contains("espn") ||
                text.contains("ten sports") || text.contains("star sports") || text.contains("willow") ||
                text.contains("bein") || text.contains("sony sports")
            val categoryMatch = when (category) {
                SportsCategory.ALL -> sportMatch
                SportsCategory.CRICKET -> text.contains(Regex("cricket|star sports|willow|ten sports|sony sports"))
                SportsCategory.FOOTBALL -> text.contains(Regex("football|soccer|bein|espn"))
                SportsCategory.OTHER -> sportMatch && !text.contains(Regex("cricket|star sports|willow|ten sports|sony sports|football|soccer|bein|espn"))
            }
            categoryMatch && (!favoritesOnly || channel.isFavorite) &&
                (query.isBlank() || text.contains(query, ignoreCase = true))
        }
    }

    val matches = remember(uiState.matches, eventFilter) {
        // The current data model stores user-entered match notes, not a verified live fixture feed.
        when (eventFilter) {
            EventFilter.ALL, EventFilter.TODAY -> uiState.matches
            EventFilter.LIVE, EventFilter.FINISHED -> emptyList()
        }
    }

    if (showCopyright) {\n        AlertDialog(\n            onDismissRequest = { showCopyright = false },\n            title = { Text("Copyright") },\n            text = { Text("Ashika TV does not host or own third-party channels or broadcasts. Streams are supplied through playlists or providers configured by the user. You are responsible for ensuring that you have the right to access each stream. All content remains the property of its respective copyright owner.") },\n            confirmButton = { TextButton(onClick = { showCopyright = false }) { Text("OK") } }\n        )\n    }\n    if (showNotice) {
        AlertDialog(
            onDismissRequest = { showNotice = false },
            title = { Text("Sports notifications") },
            text = { Text("Match alerts will be available when a verified sports schedule and notification source is connected.") },
            confirmButton = { TextButton(onClick = { showNotice = false }) { Text("OK") } }
        )
    }
    if (showRefreshInfo) {
        AlertDialog(
            onDismissRequest = { showRefreshInfo = false },
            title = { Text("Refresh sports data") },
            text = { Text("Sports fixtures are not yet connected to a live-score provider. Refresh your channel playlists from the Playlists section.") },
            confirmButton = { TextButton(onClick = { showRefreshInfo = false }) { Text("OK") } }
        )
    }

    Column(
        modifier = modifier.fillMaxSize().background(SportsBackground)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().background(SportsBackground).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("ASHIKA TV", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
            IconButton(onClick = { showNotice = true }) { Icon(Icons.Rounded.Notifications, "Notifications", tint = Color.White) }
            IconButton(onClick = { favoritesOnly = !favoritesOnly }) {
                Icon(Icons.Rounded.Star, "Toggle favorite channels", tint = if (favoritesOnly) SportsOrange else Color.White)
            }
            IconButton(onClick = { showRefreshInfo = true }) { Icon(Icons.Rounded.Refresh, "Refresh information", tint = Color.White) }
            IconButton(onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" }) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
        }

        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp),
            shape = RoundedCornerShape(14.dp),
            color = SportsPanel,
            border = androidx.compose.foundation.BorderStroke(1.dp, SportsOrange.copy(alpha = 0.65f))
        ) {
            Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("📣", color = SportsOrange)
                Spacer(Modifier.width(10.dp))
                Text("ASHIKA SPORTS  •  Your sports and live TV hub", color = Color.White, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (searchOpen) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                label = { Text("Search sports channels") },
                singleLine = true
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(
                Triple(SportsCategory.ALL, Icons.Rounded.LiveTv, "ALL"),
                Triple(SportsCategory.CRICKET, Icons.Rounded.SportsCricket, "CRICKET"),
                Triple(SportsCategory.FOOTBALL, Icons.Rounded.SportsSoccer, "FOOTBALL"),
                Triple(SportsCategory.OTHER, Icons.Rounded.SportsMma, "OTHER")
            ).forEach { (item, icon, label) ->
                Surface(
                    modifier = Modifier.weight(1f).clickable { category = item },
                    shape = RoundedCornerShape(15.dp),
                    color = if (category == item) SportsOrange.copy(alpha = 0.18f) else SportsPanel,
                    border = androidx.compose.foundation.BorderStroke(1.dp, if (category == item) SportsOrange else Color(0xFF293443))
                ) {
                    Column(Modifier.padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(icon, contentDescription = label, tint = if (category == item) SportsOrange else SportsMuted, modifier = Modifier.size(27.dp))
                        Text(label, color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            EventFilter.entries.forEach { filter ->
                FilterChip(
                    selected = eventFilter == filter,
                    onClick = { eventFilter = filter },
                    label = { Text(filter.label) }
                )
            }
        }

        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (bottomTab == 2) "TV CHANNELS" else if (bottomTab == 1) "SPORTS CHANNELS" else "LIVE EVENTS", color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(if (bottomTab == 2) uiState.allChannels.size.toString() else sportsChannels.size.toString(), color = SportsOrange, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (bottomTab == 2 || bottomTab == 1) {
                val channelList = if (bottomTab == 2) uiState.allChannels else sportsChannels
                items(channelList, key = { it.url }) { channel ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { onPlayChannel(channel) },
                        shape = RoundedCornerShape(16.dp),
                        color = SportsPanel,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.horizontalGradient(listOf(SportsOrange, SportsRed)))
                    ) {
                        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LiveTv, null, tint = SportsOrange, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(channel.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(channel.groupTitle, color = SportsMuted, style = MaterialTheme.typography.bodySmall)
                            }
                            Text("PLAY", color = SportsOrange, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (channelList.isEmpty()) item { EmptySportsCard("No channels found", "Add an authorized M3U/M3U8 playlist to populate this section.") }
            } else {
                if (matches.isEmpty()) {
                    item {
                        EmptySportsCard(
                            if (eventFilter == EventFilter.LIVE) "No verified live events" else if (eventFilter == EventFilter.FINISHED) "No finished events" else "No saved match events",
                            "A live fixture and score provider is not connected yet. Saved match notes are shown here when available."
                        )
                    }
                } else {
                    items(matches, key = { it.id }) { match ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = SportsPanel,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Brush.horizontalGradient(listOf(SportsOrange, SportsRed)))
                        ) {
                            Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Flag, null, tint = SportsOrange, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("SAVED MATCH", color = SportsMuted, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Text(match.teams, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(match.score.ifBlank { "Score not entered" }, color = SportsOrange, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.weight(1f))
                                    Text(match.matchTime, color = SportsMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().background(SportsPanel).padding(horizontal = 18.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomSportsTab("Live Events", 0, bottomTab) { bottomTab = it }
            BottomSportsTab("Sports", 1, bottomTab) { bottomTab = it }
            BottomSportsTab("TV", 2, bottomTab) { bottomTab = it }
        }
    }
}

@Composable
private fun BottomSportsTab(label: String, index: Int, selected: Int, onSelect: (Int) -> Unit) {
    Column(
        modifier = Modifier.clickable { onSelect(index) }.padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val icon = when (index) {
            0 -> Icons.Rounded.CalendarMonth
            1 -> Icons.Rounded.SportsCricket
            else -> Icons.Rounded.LiveTv
        }
        Icon(icon, contentDescription = label, tint = if (selected == index) SportsOrange else SportsMuted)
        Text(label, color = if (selected == index) Color.White else SportsMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun EmptySportsCard(title: String, description: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SportsPanel,
        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.horizontalGradient(listOf(SportsOrange, SportsRed)))
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Icon(Icons.Rounded.CheckCircle, null, tint = SportsOrange)
            Text(title, color = Color.White, fontWeight = FontWeight.Bold)
            Text(description, color = SportsMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}
