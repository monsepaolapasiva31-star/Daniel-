package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.random.Random

@Keep
@IgnoreExtraProperties
data class AvatarConfig(
    val skinToneIndex: Int = 3,
    val hairStyleIndex: Int = 2,
    val hairColorIndex: Int = 7,
    val eyeStyleIndex: Int = 0,
    val eyeColorIndex: Int = 0,
    val mouthStyleIndex: Int = 0,
    val glassesStyleIndex: Int = 0,
    val earringStyleIndex: Int = 0,
    val outfitStyleIndex: Int = 1,
    val outfitColorIndex: Int = 2,
    val prideBadgeIndex: Int = 1,
    val bgStyleIndex: Int = 1,
    val auraIndex: Int = 1,
) {
    fun toFirestoreMap(): Map<String, Any> = mapOf(
        "skinToneIndex" to skinToneIndex.coerceIn(0, 9).toLong(),
        "hairStyleIndex" to hairStyleIndex.coerceIn(0, 9).toLong(),
        "hairColorIndex" to hairColorIndex.coerceIn(0, 11).toLong(),
        "eyeStyleIndex" to eyeStyleIndex.coerceIn(0, 5).toLong(),
        "eyeColorIndex" to eyeColorIndex.coerceIn(0, 6).toLong(),
        "mouthStyleIndex" to mouthStyleIndex.coerceIn(0, 6).toLong(),
        "glassesStyleIndex" to glassesStyleIndex.coerceIn(0, 5).toLong(),
        "earringStyleIndex" to earringStyleIndex.coerceIn(0, 4).toLong(),
        "outfitStyleIndex" to outfitStyleIndex.coerceIn(0, 5).toLong(),
        "outfitColorIndex" to outfitColorIndex.coerceIn(0, 9).toLong(),
        "prideBadgeIndex" to prideBadgeIndex.coerceIn(0, 11).toLong(),
        "bgStyleIndex" to bgStyleIndex.coerceIn(0, 9).toLong(),
        "auraIndex" to auraIndex.coerceIn(0, 5).toLong(),
    )

    companion object {
        fun random(): AvatarConfig = AvatarConfig(
            skinToneIndex = Random.nextInt(0, 10),
            hairStyleIndex = Random.nextInt(0, 10),
            hairColorIndex = Random.nextInt(0, 12),
            eyeStyleIndex = Random.nextInt(0, 6),
            eyeColorIndex = Random.nextInt(0, 7),
            mouthStyleIndex = Random.nextInt(0, 7),
            glassesStyleIndex = Random.nextInt(0, 6),
            earringStyleIndex = Random.nextInt(0, 5),
            outfitStyleIndex = Random.nextInt(0, 6),
            outfitColorIndex = Random.nextInt(0, 10),
            prideBadgeIndex = Random.nextInt(1, 12),
            bgStyleIndex = Random.nextInt(0, 10),
            auraIndex = Random.nextInt(0, 6),
        )
    }
}

data class AvatarPreset(
    val id: String,
    val label: String,
    val config: AvatarConfig
)

val AvatarPresets: List<AvatarPreset> = listOf(
    AvatarPreset(
        "sol",
        "Sol Radiante",
        AvatarConfig(skinToneIndex = 4, hairStyleIndex = 3, hairColorIndex = 8, eyeStyleIndex = 1, eyeColorIndex = 3, mouthStyleIndex = 1, glassesStyleIndex = 2, earringStyleIndex = 2, outfitStyleIndex = 2, outfitColorIndex = 3, prideBadgeIndex = 1, bgStyleIndex = 2, auraIndex = 1)
    ),
    AvatarPreset(
        "trans",
        "Brisa Trans",
        AvatarConfig(skinToneIndex = 1, hairStyleIndex = 6, hairColorIndex = 9, eyeStyleIndex = 2, eyeColorIndex = 4, mouthStyleIndex = 0, glassesStyleIndex = 0, earringStyleIndex = 3, outfitStyleIndex = 3, outfitColorIndex = 5, prideBadgeIndex = 3, bgStyleIndex = 4, auraIndex = 2)
    ),
    AvatarPreset(
        "bi",
        "Fuego Bi",
        AvatarConfig(skinToneIndex = 6, hairStyleIndex = 4, hairColorIndex = 6, eyeStyleIndex = 4, eyeColorIndex = 2, mouthStyleIndex = 2, glassesStyleIndex = 3, earringStyleIndex = 1, outfitStyleIndex = 4, outfitColorIndex = 1, prideBadgeIndex = 4, bgStyleIndex = 3, auraIndex = 3)
    ),
    AvatarPreset(
        "nb",
        "Cyber Lavanda",
        AvatarConfig(skinToneIndex = 2, hairStyleIndex = 7, hairColorIndex = 7, eyeStyleIndex = 3, eyeColorIndex = 5, mouthStyleIndex = 3, glassesStyleIndex = 4, earringStyleIndex = 4, outfitStyleIndex = 1, outfitColorIndex = 7, prideBadgeIndex = 7, bgStyleIndex = 1, auraIndex = 4)
    ),
    AvatarPreset(
        "menta",
        "Menta Nocturna",
        AvatarConfig(skinToneIndex = 7, hairStyleIndex = 8, hairColorIndex = 10, eyeStyleIndex = 0, eyeColorIndex = 1, mouthStyleIndex = 4, glassesStyleIndex = 1, earringStyleIndex = 2, outfitStyleIndex = 0, outfitColorIndex = 6, prideBadgeIndex = 2, bgStyleIndex = 6, auraIndex = 5)
    ),
    AvatarPreset(
        "retro",
        "Arcoíris Retro",
        AvatarConfig(skinToneIndex = 5, hairStyleIndex = 5, hairColorIndex = 11, eyeStyleIndex = 5, eyeColorIndex = 6, mouthStyleIndex = 5, glassesStyleIndex = 5, earringStyleIndex = 1, outfitStyleIndex = 5, outfitColorIndex = 8, prideBadgeIndex = 5, bgStyleIndex = 7, auraIndex = 1)
    ),
)

enum class LookingFor(val label: String) {
    AMISTAD("Amistad"),
    COMUNIDAD("Comunidad"),
    CITAS("Citas"),
    COLAB("Colaborar"),
    TODO("De todo");

    companion object {
        fun fromRaw(raw: String?): LookingFor =
            entries.firstOrNull { it.name == raw } ?: TODO
    }
}

enum class PostTopic(val label: String) {
    PRESENTACION("Presentación"),
    ARTE("Arte"),
    DEBATE("Debate"),
    EVENTOS("Eventos"),
    APOYO("Apoyo"),
    VIBRAS("Vibras");

    companion object {
        fun fromRaw(raw: String?): PostTopic =
            entries.firstOrNull { it.name == raw } ?: VIBRAS
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val pronouns: String = "",
    val identityTags: List<String> = emptyList(),
    val bio: String = "",
    val city: String = "",
    val lookingFor: String = LookingFor.TODO.name,
    val discoverable: Boolean = true,
    val avatar: AvatarConfig = AvatarConfig(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PrivateUserSettings(
    @DocumentId val id: String = "",
    val userId: String = "",
    val blockedUids: List<String> = emptyList(),
    val guidelinesAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class UserConnection(
    @DocumentId val id: String = "",
    val targetUserId: String = "",
    val targetName: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPronouns: String = "",
    val authorAvatar: AvatarConfig = AvatarConfig(),
    val body: String = "",
    val topic: String = PostTopic.VIBRAS.name,
    val published: Boolean = true,
    val heartCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val memberUids: List<String> = emptyList(),
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

val SuggestedIdentityTags: List<String> = listOf(
    "Queer", "No binarie", "Trans", "Lesbiana", "Gay", "Bisexual",
    "Pansexual", "Asexual", "Arromántique", "Género fluido",
    "Intersex", "Aliade", "Arte", "Música", "Gaming", "Cine",
    "Lectura", "Café", "Baile", "Fotografía", "Activismo", "Deporte"
)

val SuggestedPronouns: List<String> = listOf(
    "ella/la", "él/ellos", "elle/le", "ella/elle", "él/elle", "cualquiera"
)

fun buildChatId(uidA: String, uidB: String): String =
    listOf(uidA, uidB).sorted().joinToString("_")
