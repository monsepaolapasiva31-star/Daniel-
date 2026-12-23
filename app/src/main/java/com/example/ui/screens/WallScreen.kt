package com.example.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CommunityPost
import com.example.data.PostTopic
import com.example.data.UiState
import com.example.ui.components.BlockUserDialog
import com.example.ui.components.EmptyCommunityCard
import com.example.ui.components.PrideAccentBar
import com.example.ui.components.PrismaAvatar
import com.example.ui.components.ReportContentDialog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallScreen(
    currentUserId: String,
    postsState: UiState<List<CommunityPost>>,
    heartedIds: Set<String>,
    blockedUids: Set<String>,
    isSaving: Boolean,
    onCreatePost: (body: String, topic: PostTopic, onDone: () -> Unit) -> Unit,
    onDeletePost: (String) -> Unit,
    onToggleHeart: (String) -> Unit,
    onBlockUser: (userId: String, name: String) -> Unit,
    onReportPost: (post: CommunityPost, reason: String, details: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTopic by remember { mutableStateOf<PostTopic?>(null) }
    var showComposer by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<CommunityPost?>(null) }
    var blockTarget by remember { mutableStateOf<CommunityPost?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Muro Libre",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Comparte tu voz, arte, preguntas y buenas vibras",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedTopic == null,
                        onClick = { selectedTopic = null },
                        label = { Text("Todo") }
                    )
                    PostTopic.entries.forEach { topic ->
                        FilterChip(
                            selected = selectedTopic == topic,
                            onClick = {
                                selectedTopic = if (selectedTopic == topic) null else topic
                            },
                            label = { Text(topic.label) }
                        )
                    }
                }
            }

            PrideAccentBar(modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(99.dp)))
            Spacer(Modifier.height(8.dp))

            when (postsState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                is UiState.Error -> {
                    EmptyCommunityCard(
                        title = "No pudimos cargar el muro",
                        subtitle = postsState.message,
                        modifier = Modifier.padding(top = 20.dp)
                    )
                }
                is UiState.Success -> {
                    val filtered = postsState.data.filter { post ->
                        post.authorId !in blockedUids &&
                            (selectedTopic == null || post.topic == selectedTopic!!.name)
                    }

                    if (filtered.isEmpty()) {
                        EmptyCommunityCard(
                            title = "El Muro espera tu voz",
                            subtitle = "Comparte un saludo, presume tu avatar o abre una conversación bonita con la comunidad.",
                            actionLabel = "Escribir primera publicación",
                            onAction = { showComposer = true },
                            modifier = Modifier.padding(top = 20.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                end = 16.dp,
                                top = 6.dp,
                                bottom = 120.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(filtered, key = { it.id }) { post ->
                                val isMine = post.authorId == currentUserId
                                val isHearted = post.id in heartedIds
                                CommunityPostCard(
                                    post = post,
                                    isMine = isMine,
                                    isHearted = isHearted,
                                    onToggleHeart = { onToggleHeart(post.id) },
                                    onDelete = { onDeletePost(post.id) },
                                    onReport = { reportTarget = post },
                                    onBlock = { blockTarget = post },
                                    modifier = Modifier.widthIn(max = 640.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ExtendedFloatingActionButton(
            onClick = { showComposer = true },
            icon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
            text = { Text("Publicar") },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 20.dp)
                .testTag("new_post_fab")
        )
    }

    if (showComposer) {
        var body by remember { mutableStateOf("") }
        var topic by remember { mutableStateOf(PostTopic.PRESENTACION) }

        AlertDialog(
            onDismissRequest = { showComposer = false },
            title = { Text("Publicar en Muro Libre", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PostTopic.entries.forEach { option ->
                            FilterChip(
                                selected = topic == option,
                                onClick = { topic = option },
                                label = { Text(option.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = body,
                        onValueChange = { if (it.length <= 400) body = it },
                        label = { Text("¿Qué quieres compartir hoy?") },
                        placeholder = { Text("Exprésate con autenticidad y respeto…") },
                        minLines = 4,
                        maxLines = 6,
                        supportingText = { Text("${body.length}/400") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("post_body_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreatePost(body, topic) { showComposer = false }
                    },
                    enabled = body.trim().isNotEmpty() && !isSaving,
                    modifier = Modifier.testTag("submit_post_button")
                ) {
                    Text("Publicar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showComposer = false }) { Text("Cancelar") }
            }
        )
    }

    reportTarget?.let { post ->
        ReportContentDialog(
            targetName = post.authorName,
            onDismiss = { reportTarget = null },
            onSubmit = { reason, details ->
                onReportPost(post, reason, details)
                reportTarget = null
            }
        )
    }

    blockTarget?.let { post ->
        BlockUserDialog(
            targetName = post.authorName,
            onDismiss = { blockTarget = null },
            onConfirm = {
                onBlockUser(post.authorId, post.authorName)
                blockTarget = null
            }
        )
    }
}

@Composable
private fun CommunityPostCard(
    post: CommunityPost,
    isMine: Boolean,
    isHearted: Boolean,
    onToggleHeart: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    PrismaAvatar(
                        config = post.authorAvatar,
                        size = 48.dp,
                        showPrismBorder = isMine,
                        contentDescriptionText = "Avatar de ${post.authorName}"
                    )
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = post.authorName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (post.authorPronouns.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        post.authorPronouns,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(99.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = PostTopic.fromRaw(post.topic).label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Opciones")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        if (isMine) {
                            DropdownMenuItem(
                                text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Reportar") },
                                leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onReport()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Bloquear usuario", color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    menuExpanded = false
                                    onBlock()
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = post.body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onToggleHeart,
                    modifier = Modifier.testTag("heart_post_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isHearted) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isHearted) "Quitar corazón" else "Dar corazón",
                        tint = if (isHearted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${post.heartCount}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isHearted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
