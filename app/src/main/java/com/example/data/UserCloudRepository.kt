package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class UserCloudRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeFavoriteIds(userId: String): Flow<Set<String>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/favorites"
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FavoriteTemplate::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.templateId }.toSet()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRecentEdits(userId: String): Flow<List<RecentEdit>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/recentEdits"
        emitAll(
            db.collection("users").document(userId).collection("recentEdits")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RecentEdit::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt ?: it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCustomTemplates(userId: String): Flow<List<CustomTemplate>> = flow {
        require(userId.isNotBlank()) { "userId must not be blank" }
        val path = "users/$userId/customTemplates"
        emitAll(
            db.collection("users").document(userId).collection("customTemplates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CustomTemplate::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (firestoreError != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun setFavorite(templateId: String, favorite: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/favorites/$templateId"
        return try {
            val uid = requireUserId()
            require(templateId.isNotBlank() && templateId.length <= 64) { "Invalid templateId" }
            val docRef = db.collection("users").document(uid)
                .collection("favorites").document(templateId)
            docPath = docRef.path
            if (favorite) {
                val payload = mapOf(
                    "userId" to uid,
                    "templateId" to templateId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (favorite) OperationType.CREATE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveRecentEdit(
        template: EditingTemplate,
        customPrompt: String,
        adjustments: EditingAdjustments,
        aiSummary: String?,
        localImagePath: String,
        originalImagePath: String?
    ): Result<String> {
        val editId = "edit_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recentEdits/$editId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("recentEdits").document(editId)
            docPath = docRef.path

            val safeSummary = aiSummary?.trim()?.take(400)?.takeIf { it.isNotEmpty() }
            val safeOrigPath = originalImagePath?.trim()?.take(260)?.takeIf { it.isNotEmpty() }

            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "templateId" to template.id.take(64),
                "templateName" to template.name.take(80),
                "category" to template.category.label.take(40),
                "customPrompt" to customPrompt.trim().take(500),
                "overlayText" to adjustments.overlayText.trim().take(80),
                "fontFamily" to adjustments.fontFamily.take(40),
                "textColorHex" to adjustments.textColorHex.take(9),
                "backgroundEffect" to adjustments.backgroundEffect.label.take(40),
                "intensity" to adjustments.intensity.toDouble().coerceIn(0.0, 1.0),
                "brightness" to adjustments.brightness.toDouble().coerceIn(-1.0, 1.0),
                "contrast" to adjustments.contrast.toDouble().coerceIn(0.5, 2.0),
                "saturation" to adjustments.saturation.toDouble().coerceIn(0.0, 2.0),
                "blur" to adjustments.blur.toDouble().coerceIn(0.0, 20.0),
                "aiSummary" to safeSummary,
                "localImagePath" to localImagePath.take(260),
                "originalImagePath" to safeOrigPath,
                "liked" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(editId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRecentEditAdjustments(
        editId: String,
        adjustments: EditingAdjustments,
        liked: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recentEdits/$editId"
        return try {
            val uid = requireUserId()
            require(editId.isNotBlank()) { "editId must not be blank" }
            val docRef = db.collection("users").document(uid)
                .collection("recentEdits").document(editId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "overlayText" to adjustments.overlayText.trim().take(80),
                    "fontFamily" to adjustments.fontFamily.take(40),
                    "textColorHex" to adjustments.textColorHex.take(9),
                    "backgroundEffect" to adjustments.backgroundEffect.label.take(40),
                    "intensity" to adjustments.intensity.toDouble().coerceIn(0.0, 1.0),
                    "brightness" to adjustments.brightness.toDouble().coerceIn(-1.0, 1.0),
                    "contrast" to adjustments.contrast.toDouble().coerceIn(0.5, 2.0),
                    "saturation" to adjustments.saturation.toDouble().coerceIn(0.0, 2.0),
                    "blur" to adjustments.blur.toDouble().coerceIn(0.0, 20.0),
                    "liked" to liked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteRecentEdit(editId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/recentEdits/$editId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("recentEdits").document(editId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveCustomTemplate(name: String, prompt: String, accentHex: String): Result<String> {
        val templateId = "custom_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customTemplates/$templateId"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(60)
            val cleanPrompt = prompt.trim().take(500)
            require(cleanName.isNotEmpty()) { "Preset name is required." }
            require(cleanPrompt.isNotEmpty()) { "Prompt direction is required." }
            val docRef = db.collection("users").document(uid)
                .collection("customTemplates").document(templateId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "prompt" to cleanPrompt,
                    "accentHex" to accentHex.take(9),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(templateId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
