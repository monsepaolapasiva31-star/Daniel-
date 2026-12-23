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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AvatarConfig
import com.example.data.AvatarPresets
import com.example.data.LookingFor
import com.example.data.PrivateUserSettings
import com.example.data.SuggestedIdentityTags
import com.example.data.SuggestedPronouns
import com.example.data.UserProfile
import com.example.ui.components.AvatarPalettes
import com.example.ui.components.CommunityGuidelinesDialog
import com.example.ui.components.PrideFlagMiniChip
import com.example.ui.components.PrismaAvatar

private val EditorCategories = listOf(
    "Piel", "Cabello", "Ojos", "Expresión", "Accesorios", "Atuendo", "Orgullo", "Fondo", "Aura"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AvatarStudioScreen(
    existingProfile: UserProfile?,
    settings: PrivateUserSettings?,
    isOnboarding: Boolean,
    isSaving: Boolean,
    onSave: (
        displayName: String,
        pronouns: String,
        tags: List<String>,
        bio: String,
        city: String,
        lookingFor: LookingFor,
        discoverable: Boolean,
        avatar: AvatarConfig
    ) -> Unit,
    onUnblockUser: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var avatar by remember(existingProfile?.updatedAt) {
        mutableStateOf(existingProfile?.avatar ?: AvatarPresets.first().config)
    }
    var displayName by remember(existingProfile?.displayName) {
        mutableStateOf(existingProfile?.displayName ?: "")
    }
    var pronouns by remember(existingProfile?.pronouns) {
        mutableStateOf(existingProfile?.pronouns ?: "elle/le")
    }
    var bio by remember(existingProfile?.bio) {
        mutableStateOf(existingProfile?.bio ?: "")
    }
    var city by remember(existingProfile?.city) {
        mutableStateOf(existingProfile?.city ?: "")
    }
    var lookingFor by remember(existingProfile?.lookingFor) {
        mutableStateOf(LookingFor.fromRaw(existingProfile?.lookingFor))
    }
    var discoverable by remember(existingProfile?.discoverable) {
        mutableStateOf(existingProfile?.discoverable ?: true)
    }
    var tags by remember(existingProfile?.identityTags) {
        mutableStateOf(existingProfile?.identityTags?.toMutableList() ?: mutableListOf("Queer"))
    }
    var customTagInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableIntStateOf(0) }
    var showGuidelines by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 104.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOnboarding) "¡Crea tu identidad!" else "Estudio de Avatar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (isOnboarding) {
                            "Diseña tu avatar y preséntate como tú eres"
                        } else {
                            "Personaliza cada detalle y actualiza tu perfil"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { avatar = AvatarConfig.random() },
                    modifier = Modifier.testTag("randomize_avatar_button"),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Aleatorio")
                }
            }

            // Live Avatar Stage
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(28.dp)
                    ),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(vertical = 22.dp, horizontal = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PrismaAvatar(
                            config = avatar,
                            size = 168.dp,
                            circular = false,
                            showPrismBorder = true,
                            contentDescriptionText = "Vista previa de tu avatar"
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = displayName.ifBlank { "Tu Nombre" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (pronouns.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = pronouns,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        if (avatar.prideBadgeIndex > 0) {
                            PrideFlagMiniChip(avatar.prideBadgeIndex)
                        }
                    }
                }
            }

            // Starter Style Inspirations
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        "Inspiraciones rápidas",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AvatarPresets.forEach { preset ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { avatar = preset.config }
                                .padding(6.dp)
                                .testTag("preset_${preset.id}")
                        ) {
                            PrismaAvatar(
                                config = preset.config,
                                size = 58.dp,
                                showPrismBorder = avatar == preset.config,
                                contentDescriptionText = "Estilo ${preset.label}"
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Category Tabs
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        EditorCategories.forEachIndexed { idx, label ->
                            FilterChip(
                                selected = selectedCategory == idx,
                                onClick = { selectedCategory = idx },
                                label = { Text(label) },
                                modifier = Modifier.testTag("avatar_tab_$idx")
                            )
                        }
                    }

                    // Dynamic Control Panel
                    when (selectedCategory) {
                        0 -> ColorSwatchGrid(
                            title = "Tono de piel",
                            colors = AvatarPalettes.skinTones,
                            selectedIndex = avatar.skinToneIndex,
                            onSelect = { avatar = avatar.copy(skinToneIndex = it) }
                        )
                        1 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LabelOptionGrid(
                                title = "Corte / Peinado",
                                labels = AvatarPalettes.hairStyleLabels,
                                selectedIndex = avatar.hairStyleIndex,
                                onSelect = { avatar = avatar.copy(hairStyleIndex = it) }
                            )
                            ColorSwatchGrid(
                                title = "Color (incluye arcoíris)",
                                colors = AvatarPalettes.hairColors,
                                selectedIndex = avatar.hairColorIndex,
                                rainbowLast = true,
                                onSelect = { avatar = avatar.copy(hairColorIndex = it) }
                            )
                        }
                        2 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LabelOptionGrid(
                                title = "Forma de ojos",
                                labels = AvatarPalettes.eyeStyleLabels,
                                selectedIndex = avatar.eyeStyleIndex,
                                onSelect = { avatar = avatar.copy(eyeStyleIndex = it) }
                            )
                            ColorSwatchGrid(
                                title = "Color de iris",
                                colors = AvatarPalettes.eyeColors,
                                selectedIndex = avatar.eyeColorIndex,
                                onSelect = { avatar = avatar.copy(eyeColorIndex = it) }
                            )
                        }
                        3 -> LabelOptionGrid(
                            title = "Expresión",
                            labels = AvatarPalettes.mouthStyleLabels,
                            selectedIndex = avatar.mouthStyleIndex,
                            onSelect = { avatar = avatar.copy(mouthStyleIndex = it) }
                        )
                        4 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LabelOptionGrid(
                                title = "Gafas y visores",
                                labels = AvatarPalettes.glassesStyleLabels,
                                selectedIndex = avatar.glassesStyleIndex,
                                onSelect = { avatar = avatar.copy(glassesStyleIndex = it) }
                            )
                            LabelOptionGrid(
                                title = "Aretes / Piercings",
                                labels = AvatarPalettes.earringStyleLabels,
                                selectedIndex = avatar.earringStyleIndex,
                                onSelect = { avatar = avatar.copy(earringStyleIndex = it) }
                            )
                        }
                        5 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LabelOptionGrid(
                                title = "Estilo de ropa",
                                labels = AvatarPalettes.outfitStyleLabels,
                                selectedIndex = avatar.outfitStyleIndex,
                                onSelect = { avatar = avatar.copy(outfitStyleIndex = it) }
                            )
                            ColorSwatchGrid(
                                title = "Color de atuendo",
                                colors = AvatarPalettes.outfitColors,
                                selectedIndex = avatar.outfitColorIndex,
                                onSelect = { avatar = avatar.copy(outfitColorIndex = it) }
                            )
                        }
                        6 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Pin de orgullo",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AvatarPalettes.prideFlags.forEachIndexed { idx, (name, stripes) ->
                                    val selected = avatar.prideBadgeIndex == idx
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable { avatar = avatar.copy(prideBadgeIndex = idx) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (stripes.isNotEmpty()) {
                                                Column(
                                                    modifier = Modifier
                                                        .size(width = 18.dp, height = 12.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                ) {
                                                    stripes.forEach { c ->
                                                        Box(Modifier.fillMaxWidth().weight(1f).background(c))
                                                    }
                                                }
                                            }
                                            Text(name, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                        7 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Fondo atmosférico",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AvatarPalettes.backgrounds.forEachIndexed { idx, pair ->
                                    val selected = avatar.bgStyleIndex == idx
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(pair))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) Color.White else MaterialTheme.colorScheme.outline,
                                                shape = CircleShape
                                            )
                                            .clickable { avatar = avatar.copy(bgStyleIndex = idx) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Seleccionado", tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            }
                        }
                        8 -> LabelOptionGrid(
                            title = "Aura especial",
                            labels = AvatarPalettes.auraLabels,
                            selectedIndex = avatar.auraIndex,
                            onSelect = { avatar = avatar.copy(auraIndex = it) }
                        )
                    }
                }
            }

            // Profile Identity Form
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Tu perfil en Prisma",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { if (it.length <= 32) displayName = it },
                        label = { Text("Nombre elegido") },
                        placeholder = { Text("Como te gusta que te llamen") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    OutlinedTextField(
                        value = pronouns,
                        onValueChange = { if (it.length <= 32) pronouns = it },
                        label = { Text("Pronombres (texto libre)") },
                        placeholder = { Text("Ej: elle/le, ella/la, he/they...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_pronouns_input")
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SuggestedPronouns.forEach { p ->
                            FilterChip(
                                selected = pronouns.equals(p, ignoreCase = true),
                                onClick = { pronouns = p },
                                label = { Text(p, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = city,
                        onValueChange = { if (it.length <= 40) city = it },
                        label = { Text("Ciudad o zona (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = bio,
                        onValueChange = { if (it.length <= 240) bio = it },
                        label = { Text("Bio libre") },
                        placeholder = { Text("Cuéntanos tus gustos, vibra o lo que te apasiona...") },
                        minLines = 3,
                        maxLines = 4,
                        supportingText = { Text("${bio.length}/240") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input")
                    )

                    Text(
                        "¿Qué estás buscando?",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        LookingFor.entries.forEach { item ->
                            FilterChip(
                                selected = lookingFor == item,
                                onClick = { lookingFor = item },
                                label = { Text(item.label) }
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Identity & Interest Tags (custom + suggestions)
                    Text(
                        "Etiquetas de identidad e intereses (${tags.size}/8)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customTagInput,
                            onValueChange = { if (it.length <= 20) customTagInput = it },
                            label = { Text("Añadir etiqueta propia") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                val clean = customTagInput.trim()
                                if (clean.isNotEmpty() && tags.size < 8 && tags.none { it.equals(clean, true) }) {
                                    tags = (tags + clean).toMutableList()
                                    customTagInput = ""
                                }
                            },
                            modifier = Modifier.testTag("add_custom_tag_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Añadir etiqueta", tint = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(99.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        IconButton(
                                            onClick = { tags = tags.filterNot { it == tag }.toMutableList() }
                                        ) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = "Quitar $tag",
                                                modifier = Modifier.size(16.dp),
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SuggestedIdentityTags.filter { s -> tags.none { it.equals(s, true) } }.take(12).forEach { suggestion ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    if (tags.size < 8) {
                                        tags = (tags + suggestion).toMutableList()
                                    }
                                },
                                label = { Text("+ $suggestion", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Visible en Descubrir", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Otras personas podrán ver tu avatar y saludarte",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = discoverable,
                            onCheckedChange = { discoverable = it }
                        )
                    }

                    Button(
                        onClick = {
                            onSave(displayName, pronouns, tags, bio, city, lookingFor, discoverable, avatar)
                        },
                        enabled = !isSaving && displayName.trim().length >= 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("save_profile_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                if (isOnboarding) "Entrar a Prisma" else "Guardar cambios",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Safety & Account Card
            if (!isOnboarding) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Comunidad y cuenta", style = MaterialTheme.typography.titleMedium)

                        val blockedCount = settings?.blockedUids?.size ?: 0
                        if (blockedCount > 0) {
                            Text(
                                "Perfiles bloqueados ($blockedCount)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            settings?.blockedUids?.forEach { blockedUid ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                                        Text("ID: ${blockedUid.take(10)}…", style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton(onClick = { onUnblockUser(blockedUid) }) {
                                        Text("Desbloquear")
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showGuidelines = true },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Normas")
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sign_out_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Salir")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuidelines) {
        CommunityGuidelinesDialog(onDismiss = { showGuidelines = false })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorSwatchGrid(
    title: String,
    colors: List<Color>,
    selectedIndex: Int,
    rainbowLast: Boolean = false,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            colors.forEachIndexed { idx, color ->
                val selected = selectedIndex == idx
                val isRainbow = rainbowLast && idx == colors.lastIndex
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .then(
                            if (isRainbow) {
                                Modifier.background(
                                    Brush.sweepGradient(
                                        listOf(Color(0xFFFF5D9E), Color(0xFFFFBE55), Color(0xFF4CE8C2), Color(0xFF5BCEFA), Color(0xFFA78BFA), Color(0xFFFF5D9E))
                                    )
                                )
                            } else {
                                Modifier.background(color)
                            }
                        )
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.outline,
                            shape = CircleShape
                        )
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        val checkColor = if (color.red + color.green + color.blue > 2.0f && !isRainbow) Color.Black else Color.White
                        Icon(Icons.Rounded.Check, contentDescription = "Seleccionado", tint = checkColor, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LabelOptionGrid(
    title: String,
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            labels.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedIndex == idx,
                    onClick = { onSelect(idx) },
                    label = { Text(label) }
                )
            }
        }
    }
}
