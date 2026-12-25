package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CalendarEvent
import com.example.model.ContactItem
import com.example.ui.theme.NovaAmber
import com.example.ui.theme.NovaEmerald
import com.example.ui.theme.NovaRose
import com.example.ui.theme.NovaSapphire
import com.example.util.ExternalIntents
import java.text.SimpleDateFormat
import java.util.Calendar

@Composable
fun ContactsScreen(
    contacts: List<ContactItem>,
    onAddContact: (name: String, phone: String, email: String, relation: String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteContact: (String) -> Unit,
    onCallPlaced: (number: String, name: String) -> Unit
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    val filtered = remember(contacts, query, favoritesOnly) {
        contacts
            .filter { !favoritesOnly || it.favorite }
            .filter {
                query.isBlank() ||
                    it.name.contains(query, true) ||
                    it.phone.contains(query, true) ||
                    it.relation.contains(query, true)
            }
            .sortedWith(compareByDescending<ContactItem> { it.favorite }.thenBy { it.name })
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = NovaSapphire,
                contentColor = Color(0xFF04101C),
                modifier = Modifier.testTag("contacts_add_fab")
            ) {
                Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Contact")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text("Contacts", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${contacts.size} saved • ${contacts.count { it.favorite }} favorites",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, number or label…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("contacts_search_input")
            )
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !favoritesOnly,
                    onClick = { favoritesOnly = false },
                    label = { Text("All (${contacts.size})") }
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = true },
                    label = { Text("Favorites (${contacts.count { it.favorite }})") },
                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(15.dp)) }
                )
            }
            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { c ->
                    val initials = remember(c.name) {
                        c.name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
                            .ifBlank { "?" }
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(c.accentHex).copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(initials, color = Color(c.accentHex), fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        "${c.phone} • ${c.relation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(c.id) }) {
                                    Icon(
                                        if (c.favorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = "Favorite ${c.name}",
                                        tint = if (c.favorite) NovaAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                IconButton(
                                    onClick = {
                                        onCallPlaced(c.phone, c.name)
                                        ExternalIntents.openRealDialer(context, c.phone)
                                    }
                                ) {
                                    Icon(Icons.Rounded.Call, contentDescription = "Call ${c.name}", tint = NovaEmerald)
                                }
                                IconButton(onClick = { ExternalIntents.openRealSms(context, c.phone) }) {
                                    Icon(Icons.Rounded.Sms, contentDescription = "SMS ${c.name}", tint = NovaSapphire)
                                }
                                IconButton(
                                    onClick = {
                                        val digits = c.phone.filter { it.isDigit() }
                                        if (digits.isNotEmpty()) {
                                            ExternalIntents.openExternalUrl(context, "https://wa.me/$digits")
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "WhatsApp ${c.name}", tint = Color(0xFF25D366))
                                }
                                IconButton(
                                    onClick = {
                                        ExternalIntents.shareText(
                                            context,
                                            c.name,
                                            "${c.name}\nPhone: ${c.phone}${if (c.email.isNotBlank()) "\nEmail: ${c.email}" else ""}"
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share ${c.name}")
                                }
                                IconButton(onClick = { onDeleteContact(c.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete ${c.name}", tint = NovaRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var relation by remember { mutableStateOf("Mobile") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("New Contact") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, singleLine = true)
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone number") }, singleLine = true)
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, singleLine = true)
                    OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("Label (Friend / Work / Family)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = name.isNotBlank() && phone.isNotBlank(),
                    onClick = {
                        onAddContact(name.trim(), phone.trim(), email.trim(), relation.trim().ifBlank { "Mobile" })
                        showAdd = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun CalendarScreen(
    events: List<CalendarEvent>,
    onAddEvent: (title: String, day: Int, month: Int, year: Int, timeLabel: String, note: String, colorHex: Long) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    val platformLocale = LocalLocale.current.platformLocale
    val today = remember { Calendar.getInstance() }
    var shownYear by remember { mutableIntStateOf(today.get(Calendar.YEAR)) }
    var shownMonth by remember { mutableIntStateOf(today.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(today.get(Calendar.DAY_OF_MONTH)) }
    var showAdd by remember { mutableStateOf(false) }

    val monthCal = remember(shownYear, shownMonth) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, shownYear)
            set(Calendar.MONTH, shownMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val monthTitle = remember(shownYear, shownMonth, platformLocale) {
        SimpleDateFormat("MMMM yyyy", platformLocale).format(monthCal.time)
    }
    val firstDayOffset = monthCal.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = monthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val dayEvents = remember(events, shownYear, shownMonth, selectedDay) {
        events.filter { it.year == shownYear && it.month == shownMonth && it.dayOfMonth == selectedDay }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAdd = true },
                containerColor = NovaRose,
                contentColor = Color.White,
                modifier = Modifier.testTag("calendar_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Event")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (shownMonth == 0) {
                            shownMonth = 11
                            shownYear -= 1
                        } else shownMonth -= 1
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                    }
                    Text(monthTitle, style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = {
                        if (shownMonth == 11) {
                            shownMonth = 0
                            shownYear += 1
                        } else shownMonth += 1
                    }) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                    }
                }
                TextButton(onClick = {
                    shownYear = today.get(Calendar.YEAR)
                    shownMonth = today.get(Calendar.MONTH)
                    selectedDay = today.get(Calendar.DAY_OF_MONTH)
                }) {
                    Text("Today")
                }
            }

            // Weekday labels
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                    Text(
                        text = d,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }

            // Calendar Grid
            val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
            Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (row in 0 until totalCells / 7) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            for (col in 0..6) {
                                val cellIdx = row * 7 + col
                                val dayNum = cellIdx - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val isToday = shownYear == today.get(Calendar.YEAR) &&
                                        shownMonth == today.get(Calendar.MONTH) &&
                                        dayNum == today.get(Calendar.DAY_OF_MONTH)
                                    val isSelected = dayNum == selectedDay
                                    val hasEvents = events.any {
                                        it.year == shownYear && it.month == shownMonth && it.dayOfMonth == dayNum
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> NovaSapphire
                                                    isToday -> NovaSapphire.copy(alpha = 0.22f)
                                                    else -> Color.Transparent
                                                }
                                            )
                                            .clickable { selectedDay = dayNum },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$dayNum",
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    color = when {
                                                        isSelected -> Color(0xFF04101C)
                                                        isToday -> NovaSapphire
                                                        else -> MaterialTheme.colorScheme.onSurface
                                                    },
                                                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
                                                )
                                            )
                                            if (hasEvents) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) Color(0xFF04101C) else NovaRose)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                }
                            }
                        }
                    }
                }
            }

            Text(
                "Schedule • Day $selectedDay",
                style = MaterialTheme.typography.titleMedium
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 84.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (dayEvents.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("No events on this day. Tap + to add one.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    items(dayEvents, key = { it.id }) { ev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .border(1.dp, Color(ev.accentHex).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color(ev.accentHex))
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${ev.timeLabel}${if (ev.note.isNotBlank()) " • ${ev.note}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete event", tint = NovaRose)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var timeLabel by remember { mutableStateOf("10:00 AM") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Event • Day $selectedDay") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = timeLabel, onValueChange = { timeLabel = it }, label = { Text("Time (e.g. 02:30 PM)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") })
                }
            },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val palette = listOf(0xFF38BDF8L, 0xFF10B981L, 0xFFF59E0BL, 0xFFEC4899L, 0xFF8B5CF6L)
                        onAddEvent(title.trim(), selectedDay, shownMonth, shownYear, timeLabel.trim().ifBlank { "All day" }, note.trim(), palette.random())
                        showAdd = false
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) { Text("Cancel") }
            }
        )
    }
}
