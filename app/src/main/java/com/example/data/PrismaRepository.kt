package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PrismaRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Debes iniciar sesión con Google primero.")

    private fun <T> Flow<T>.handleStreamError(
        uid: String,
        operation: OperationType,
        path: String
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
        throw error
    }

    // --- PROFILES ---

    fun observeMyProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "profiles/$userId"
        emitAll(
            db.collection("profiles").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleStreamError(userId, OperationType.GET, path)
        )
    }

    fun observeDiscoverProfiles(currentUserId: String): Flow<List<UserProfile>> = flow {
        val path = "profiles"
        emitAll(
            db.collection("profiles")
                .whereEqualTo("discoverable", true)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .handleStreamError(currentUserId, OperationType.LIST, path)
        )
    }

    suspend fun saveProfile(
        displayName: String,
        pronouns: String,
        identityTags: List<String>,
        bio: String,
        city: String,
        lookingFor: LookingFor,
        discoverable: Boolean,
        avatar: AvatarConfig
    ): Result<Unit> {
        var docPath = "profiles"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(32)
            require(cleanName.length >= 2) { "El nombre debe tener al menos 2 caracteres." }
            val cleanPronouns = pronouns.trim().take(32)
            val cleanTags = identityTags.map { it.trim().take(24) }.filter { it.isNotEmpty() }.distinct().take(8)
            val cleanBio = bio.trim().take(240)
            val cleanCity = city.trim().take(40)

            val docRef = db.collection("profiles").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()

            if (!existing.exists()) {
                val createPayload = mapOf(
                    "userId" to uid,
                    "displayName" to cleanName,
                    "pronouns" to cleanPronouns,
                    "identityTags" to cleanTags,
                    "bio" to cleanBio,
                    "city" to cleanCity,
                    "lookingFor" to lookingFor.name,
                    "discoverable" to discoverable,
                    "avatar" to avatar.toFirestoreMap(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to cleanName,
                    "pronouns" to cleanPronouns,
                    "identityTags" to cleanTags,
                    "bio" to cleanBio,
                    "city" to cleanCity,
                    "lookingFor" to lookingFor.name,
                    "discoverable" to discoverable,
                    "avatar" to avatar.toFirestoreMap(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- PRIVATE SETTINGS & BLOCKING ---

    fun observePrivateSettings(userId: String): Flow<PrivateUserSettings?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        PrivateUserSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleStreamError(userId, OperationType.GET, path)
        )
    }

    suspend fun acceptGuidelines(): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "blockedUids" to emptyList<String>(),
                        "guidelinesAccepted" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "guidelinesAccepted" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun blockUser(targetUserId: String): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid)
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "blockedUids" to listOf(targetUserId),
                        "guidelinesAccepted" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                val current = (existing.get("blockedUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableSet()
                    ?: mutableSetOf()
                current.add(targetUserId)
                docRef.update(
                    mapOf(
                        "blockedUids" to current.take(50),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun unblockUser(targetUserId: String): Result<Unit> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                val current = (existing.get("blockedUids") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.filter { it != targetUserId }
                    ?: emptyList()
                docRef.update(
                    mapOf(
                        "blockedUids" to current,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- CONNECTIONS (DESTELLOS) ---

    fun observeConnections(userId: String): Flow<List<UserConnection>> = flow {
        val path = "users/$userId/connections"
        emitAll(
            db.collection("users").document(userId).collection("connections")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserConnection::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamError(userId, OperationType.LIST, path)
        )
    }

    suspend fun toggleConnection(targetUserId: String, targetName: String, currentlySaved: Boolean): Result<Boolean> {
        var docPath = "users"
        return try {
            val uid = requireUserId()
            require(targetUserId.isNotBlank() && targetUserId != uid)
            val docRef = db.collection("users").document(uid)
                .collection("connections").document(targetUserId)
            docPath = docRef.path
            if (currentlySaved) {
                docRef.delete().await()
                Result.success(false)
            } else {
                docRef.set(
                    mapOf(
                        "targetUserId" to targetUserId,
                        "targetName" to targetName.trim().take(32).ifEmpty { "Persona" },
                        "note" to "Destello enviado",
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- COMMUNITY WALL POSTS ---

    fun observePosts(currentUserId: String): Flow<List<CommunityPost>> = flow {
        val path = "posts"
        emitAll(
            db.collection("posts")
                .whereEqualTo("published", true)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityPost::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .handleStreamError(currentUserId, OperationType.LIST, path)
        )
    }

    suspend fun createPost(
        authorName: String,
        authorPronouns: String,
        authorAvatar: AvatarConfig,
        body: String,
        topic: PostTopic
    ): Result<Unit> {
        var docPath = "posts"
        return try {
            val uid = requireUserId()
            val cleanBody = body.trim().take(400)
            require(cleanBody.isNotEmpty()) { "Escribe un mensaje antes de publicar." }
            val cleanName = authorName.trim().take(32).ifEmpty { "Prisma" }
            val cleanPronouns = authorPronouns.trim().take(32)

            val docRef = db.collection("posts").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to cleanName,
                    "authorPronouns" to cleanPronouns,
                    "authorAvatar" to authorAvatar.toFirestoreMap(),
                    "body" to cleanBody,
                    "topic" to topic.name,
                    "published" to true,
                    "heartCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        val docPath = "posts/$postId"
        return try {
            requireUserId()
            require(postId.isNotBlank())
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePostHeart(postId: String): Result<Boolean> {
        val postPath = "posts/$postId"
        return try {
            val uid = requireUserId()
            val postRef = db.collection("posts").document(postId)
            val heartRef = postRef.collection("hearts").document(uid)
            val added = db.runTransaction { tx ->
                val postSnap = tx.get(postRef)
                val heartSnap = tx.get(heartRef)
                val currentCount = postSnap.getLong("heartCount") ?: 0L
                if (heartSnap.exists()) {
                    val nextCount = (currentCount - 1L).coerceAtLeast(0L)
                    tx.delete(heartRef)
                    tx.update(
                        postRef,
                        mapOf(
                            "heartCount" to nextCount,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    false
                } else {
                    tx.set(
                        heartRef,
                        mapOf(
                            "userId" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.update(
                        postRef,
                        mapOf(
                            "heartCount" to currentCount + 1L,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    true
                }
            }.await()
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, postPath)
            Result.failure(e)
        }
    }

    suspend fun fetchMyHeartedPostIds(postIds: List<String>): Set<String> {
        val uid = auth.currentUser?.uid ?: return emptySet()
        if (postIds.isEmpty()) return emptySet()
        val result = mutableSetOf<String>()
        postIds.take(40).forEach { postId ->
            try {
                val snap = db.collection("posts").document(postId)
                    .collection("hearts").document(uid).get().await()
                if (snap.exists()) result.add(postId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Non-critical decoration
            }
        }
        return result
    }

    // --- DIRECT CHATS ---

    fun observeChats(userId: String): Flow<List<ChatThread>> = flow {
        val path = "chats"
        emitAll(
            db.collection("chats")
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .handleStreamError(userId, OperationType.LIST, path)
        )
    }

    fun observeMessages(chatId: String, currentUserId: String): Flow<List<ChatMessage>> = flow {
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("memberUids", currentUserId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .handleStreamError(currentUserId, OperationType.LIST, path)
        )
    }

    suspend fun ensureChatThread(
        myName: String,
        otherUserId: String,
        otherName: String
    ): Result<String> {
        var docPath = "chats"
        return try {
            val uid = requireUserId()
            require(otherUserId.isNotBlank() && otherUserId != uid)
            val members = listOf(uid, otherUserId).sorted()
            val chatId = members.joinToString("_")
            val chatRef = db.collection("chats").document(chatId)
            docPath = chatRef.path
            val snap = chatRef.get().await()
            if (!snap.exists()) {
                chatRef.set(
                    mapOf(
                        "memberUids" to members,
                        "memberNames" to mapOf(
                            uid to myName.trim().take(32).ifEmpty { "Tú" },
                            otherUserId to otherName.trim().take(32).ifEmpty { "Persona" },
                        ),
                        "lastMessage" to "",
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        memberUids: List<String>,
        text: String
    ): Result<Unit> {
        val docPath = "chats/$chatId/messages"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(500)
            require(cleanText.isNotEmpty()) { "Escribe un mensaje." }
            require(memberUids.size == 2 && uid in memberUids)

            val chatRef = db.collection("chats").document(chatId)
            val msgRef = chatRef.collection("messages").document()
            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "memberUids" to memberUids,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "lastMessage" to cleanText,
                    "lastSenderId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    // --- SAFETY REPORTS ---

    suspend fun submitReport(
        targetId: String,
        targetType: String,
        reason: String,
        details: String
    ): Result<Unit> {
        var docPath = "reports"
        return try {
            val uid = requireUserId()
            require(targetId.isNotBlank())
            val safeType = if (targetType in listOf("PROFILE", "POST", "MESSAGE")) targetType else "PROFILE"
            val docRef = db.collection("reports").document()
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetId" to targetId.take(128),
                    "targetType" to safeType,
                    "reason" to reason.trim().take(60).ifEmpty { "Otro" },
                    "details" to details.trim().take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
