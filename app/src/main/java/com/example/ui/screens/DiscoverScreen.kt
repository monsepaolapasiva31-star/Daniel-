package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.LookingFor
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.BlockUserDialog
import com.example.ui.components.EmptyCommunityCard
import com.example.ui.components.PrideAccentBar
import com.example.ui.components.PrideFlagMiniChip
import com.example.ui.components.PrismaAvatar
import com.example.ui.components.ReportContentDialog

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    currentUserId: String,
    profilesState: UiState<List<UserProfile>>,
    blockedUids: Set<String>,
    connectedUids: Set<String>,
    onToggleConnection: (UserProfile, Boolean) -> Unit,
    onStartChat: (UserProfile) -> Unit,
    onBlockUser: (UserProfile) -> Unit,
    onReportUser: (UserProfile, String, String) -> Unit,
    onNavigateToAvatar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<LookingFor?>(null) }
    var inspectedProfile by remember { mutableStateOf<UserProfile?>(null) }
    var reportTarget by remember { mutableStateOf<UserProfile?>(null) }
    var blockTarget by remember { mutableStateOf<UserProfile?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        // Header & Search
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Descubrir",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Conecta con personas reales de tu comunidad",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onNavigateToAvatar,
                    modifier = Modifier.testTag("discover_edit_avatar_button")
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = "Editar mi avatar",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar nombre, pronombre, ciudad o etiqueta…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Limpiar búsqueda")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input")
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == null,
                    onClick = { selectedFilter = null },
                    label = { Text("Todos") }
                )
                LookingFor.entries.forEach { option ->
                    FilterChip(
                        selected = selectedFilter == option,
                        onClick = {
                            selectedFilter = if (selectedFilter == option) null else option
                        },
                        label = { Text(option.label) }
                    )
                }
            }
        }

        PrideAccentBar(modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(99.dp)))
        Spacer(Modifier.height(8.dp))

        when (profilesState) {
            is UiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is UiState.Error -> {
                EmptyCommunityCard(
                    title = "No pudimos cargar los perfiles",
                    subtitle = profilesState.message,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
            is UiState.Success -> {
                val query = searchQuery.trim().lowercase()
                val filtered = profilesState.data.filter { profile ->
                    profile.userId !in blockedUids &&
                        (selectedFilter == null || profile.lookingFor == selectedFilter!!.name) &&
                        (query.isEmpty() ||
                            profile.displayName.lowercase().contains(query) ||
                            profile.pronouns.lowercase().contains(query) ||
                            profile.city.lowercase().contains(query) ||
                            profile.identityTags.any { it.lowercase().contains(query) })
                }

                if (filtered.isEmpty()) {
                    EmptyCommunityCard(
                        title = if (query.isNotEmpty() || selectedFilter != null) {
                            "Sin coincidencias todavía"
                        } else {
                            "¡Sé de las primeras personas!"
                        },
                        subtitle = if (query.isNotEmpty() || selectedFilter != null) {
                            "Prueba limpiando los filtros para ver a más personas de Prisma."
                        } else {
                            "Aún no hay otros perfiles visibles. Personaliza tu avatar y saluda en el Muro Libre para encender la comunidad."
                        },
                        actionLabel = "Personalizar mi avatar",
                        onAction = onNavigateToAvatar,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 168.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 6.dp,
                            bottom = 104.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered, key = { it.userId }) { profile ->
                            val isMe = profile.userId == currentUserId
                            val isConnected = profile.userId in connectedUids
                            ProfileGridCard(
                                profile = profile,
                                isMe = isMe,
                                isConnected = isConnected,
                                onClick = { inspectedProfile = profile },
                                onToggleConnection = {
                                    if (!isMe) onToggleConnection(profile, isConnected)
                                }
                            )
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }

    // Profile Detail Bottom Sheet
    val detail = inspectedProfile
    if (detail != null) {
        val isMe = detail.userId == currentUserId
        val isConnected = detail.userId in connectedUids
        var menuExpanded by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { inspectedProfile = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!isMe) {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones de seguridad")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Reportar perfil") },
                                    leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        reportTarget = detail
                                        inspectedProfile = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Bloquear", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                    onClick = {
                                        menuExpanded = false
                                        blockTarget = detail
                                        inspectedProfile = null
                                    }
                                )
                            }
                        }
                    }
                }

                PrismaAvatar(
                    config = detail.avatar,
                    size = 132.dp,
                    circular = false,
                    showPrismBorder = true,
                    contentDescriptionText = "Avatar de ${detail.displayName}"
                )

                Text(
                    text = detail.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (detail.pronouns.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = detail.pronouns,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                    PrideFlagMiniChip(detail.avatar.prideBadgeIndex)
                }

                if (detail.city.isNotBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                        Text(detail.city, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (detail.bio.isNotBlank()) {
                    Text(
                        text = detail.bio,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (detail.identityTags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        detail.identityTags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(99.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Text(
                                    tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "Busca: ${LookingFor.fromRaw(detail.lookingFor).label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(Modifier.height(4.dp))

                if (isMe) {
                    Button(
                        onClick = {
                            inspectedProfile = null
                            onNavigateToAvatar()
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Editar mi avatar y perfil")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onToggleConnection(detail, isConnected) },
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(
                                if (isConnected) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isConnected) "Destello ✓" else "Destello")
                        }
                        Button(
                            onClick = {
                                inspectedProfile = null
                                onStartChat(detail)
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(52.dp)
                                .testTag("start_chat_button"),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Mensaje")
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    reportTarget?.let { target ->
        ReportContentDialog(
            targetName = target.displayName,
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                onReportUser(target, reason, details)
                reportTarget = null
            }
        )
    }

    blockTarget?.let { target ->
        BlockUserDialog(
            targetName = target.displayName,
            onDismiss = { blockTarget = null },
            onConfirm = {
                onBlockUser(target)
                blockTarget = null
            }
        )
    }
}

@Composable
private fun ProfileGridCard(
    profile: UserProfile,
    isMe: Boolean,
    isConnected: Boolean,
    onClick: () -> Unit,
    onToggleConnection: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("profile_card_${profile.userId}"),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    PrismaAvatar(
                        config = profile.avatar,
                        size = 104.dp,
                        circular = false,
                        showPrismBorder = isMe || isConnected,
                        contentDescriptionText = "Avatar de ${profile.displayName}"
                    )
                }
                if (isMe) {
                    Surface(
                        modifier = Modifier.align(Alignment.TopStart),
                        shape = RoundedCornerShape(99.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            "Tú",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onToggleConnection,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            imageVector = if (isConnected) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = if (isConnected) "Quitar destello" else "Enviar destello",
                            tint = if (isConnected) MaterialTheme.colorScheme.tertiary else Color.White,
                            modifier = Modifier
                                .size(26.dp)
                                .background(Color(0x66100B1B), RoundedCornerShape(99.dp))
                                .padding(4.dp)
                        )
                    }
                }
            }

            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (profile.pronouns.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                ) {
                    Text(
                        text = profile.pronouns,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val vibeText = buildString {
                append(LookingFor.fromRaw(profile.lookingFor).label)
                if (profile.city.isNotBlank()) append(" · ${profile.city}")
            }
            Text(
                text = vibeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (profile.identityTags.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surfaceElevatedOrFallback()
                                )
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.identityTags.take(2).joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun androidx.compose.material3.ColorScheme.surfaceElevatedOrFallback(): Color = surfaceContainerHighest
