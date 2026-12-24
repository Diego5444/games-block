package com.example.data

import android.content.Context
import com.example.R
import com.example.model.DifficultyMode
import com.example.model.LeaderboardEntryDoc
import com.example.model.LocalGameData
import com.example.model.UserProgressDoc
import com.google.firebase.Firebase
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

/**
 * Repository for Firestore cloud backup & anonymized leaderboard sync.
 * Always initializes FirebaseFirestore with R.string.firestore_database_id.
 */
class CloudLeaderboardRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Inicia sesión con Google para sincronizar con Firestore.")
        }
        return uid
    }

    /**
     * Real-time global leaderboard observing PUBLIC anonymized records only.
     * Matches firestore.rules allow list: resource.data.visibility == 'PUBLIC'.
     * Sorted client-side to avoid requiring composite indexes on fresh databases.
     */
    fun observePublicLeaderboard(currentUserId: String): Flow<List<LeaderboardEntryDoc>> = flow {
        require(currentUserId.isNotBlank()) { "User ID must not be blank" }
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntryDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<LeaderboardEntryDoc> { it.classicHighScore }
                            .thenByDescending { it.totalStars }
                            .thenByDescending { it.unlockedLevel }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    /**
     * Syncs local vault summary into /users/{uid} (private backup) and /leaderboard/{uid} (anonymized alias).
     * Creates with createdAt serverTimestamp if missing, otherwise performs a partial update preserving createdAt.
     */
    suspend fun syncProgressAndLeaderboard(data: LocalGameData): Result<Unit> {
        var activePath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val safeAlias = data.playerAlias.trim().let {
                if (it.length in 3..32) it else LocalDataVault.generateRandomAlias()
            }
            val safeHighScore = data.classicHighScore.coerceIn(0, 100_000_000)
            val safeUnlocked = data.unlockedLevel.coerceIn(1, 315)
            val safeStars = data.totalStarsEarned.coerceIn(0, 945)
            val safeLines = data.totalLinesCleared.coerceIn(0, 10_000_000)
            val safeCombo = data.maxComboStreak.coerceIn(0, 10_000)
            val safeGames = data.gamesPlayed.coerceIn(0, 10_000_000)
            val safeDifficulty = DifficultyMode.fromNameSafe(data.difficultyMode).name
            val safeVisibility = if (data.cloudLeaderboardPublic) "PUBLIC" else "PRIVATE"

            // 1. Sync private profile backup at /users/{uid}
            val userDocRef = db.collection("users").document(uid)
            activePath = userDocRef.path
            val userSnapshot = userDocRef.get().await()
            if (!userSnapshot.exists()) {
                val createUserPayload = mapOf(
                    "userId" to uid,
                    "playerAlias" to safeAlias,
                    "classicHighScore" to safeHighScore,
                    "unlockedLevel" to safeUnlocked,
                    "totalStars" to safeStars,
                    "totalLinesCleared" to safeLines,
                    "maxComboStreak" to safeCombo,
                    "gamesPlayed" to safeGames,
                    "difficulty" to safeDifficulty,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.set(createUserPayload).await()
            } else {
                val updateUserPayload = mapOf(
                    "playerAlias" to safeAlias,
                    "classicHighScore" to safeHighScore,
                    "unlockedLevel" to safeUnlocked,
                    "totalStars" to safeStars,
                    "totalLinesCleared" to safeLines,
                    "maxComboStreak" to safeCombo,
                    "gamesPlayed" to safeGames,
                    "difficulty" to safeDifficulty,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userDocRef.update(updateUserPayload).await()
            }

            // 2. Sync anonymized public/private record at /leaderboard/{uid}
            val leaderRef = db.collection("leaderboard").document(uid)
            activePath = leaderRef.path
            val leaderSnapshot = leaderRef.get().await()
            if (!leaderSnapshot.exists()) {
                val createLeaderPayload = mapOf(
                    "userId" to uid,
                    "playerAlias" to safeAlias,
                    "classicHighScore" to safeHighScore,
                    "unlockedLevel" to safeUnlocked,
                    "totalStars" to safeStars,
                    "maxComboStreak" to safeCombo,
                    "totalLinesCleared" to safeLines,
                    "difficulty" to safeDifficulty,
                    "visibility" to safeVisibility,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                leaderRef.set(createLeaderPayload).await()
            } else {
                val updateLeaderPayload = mapOf(
                    "playerAlias" to safeAlias,
                    "classicHighScore" to safeHighScore,
                    "unlockedLevel" to safeUnlocked,
                    "totalStars" to safeStars,
                    "maxComboStreak" to safeCombo,
                    "totalLinesCleared" to safeLines,
                    "difficulty" to safeDifficulty,
                    "visibility" to safeVisibility,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                leaderRef.update(updateLeaderPayload).await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, activePath)
            Result.failure(e)
        }
    }

    /**
     * Syncs an individual Adventure level record at /users/{uid}/levelRecords/{levelId}.
     */
    suspend fun syncLevelRecord(levelId: Int, bestScore: Int, stars: Int): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/levelRecords/$levelId"
        return try {
            val uid = requireUserId()
            val safeLevelId = levelId.coerceIn(1, 315)
            val safeScore = bestScore.coerceIn(0, 100_000_000)
            val safeStars = stars.coerceIn(0, 3)

            val docRef = db.collection("users")
                .document(uid)
                .collection("levelRecords")
                .document(safeLevelId.toString())
            docPath = docRef.path

            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "levelId" to safeLevelId,
                        "bestScore" to safeScore,
                        "stars" to safeStars,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val prevScore = (existing.data?.get("bestScore") as? Number)?.toInt() ?: 0
                val prevStars = (existing.data?.get("stars") as? Number)?.toInt() ?: 0
                docRef.update(
                    mapOf(
                        "bestScore" to maxOf(prevScore, safeScore),
                        "stars" to maxOf(prevStars, safeStars),
                        "updatedAt" to FieldValue.serverTimestamp()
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

    /**
     * Fetches the authenticated user's cloud backup document and optional per-level records.
     */
    suspend fun fetchUserProgress(): Result<UserProgressDoc?> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            val doc = snapshot.toObject(
                UserProgressDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(doc)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchLevelRecords(): Result<Map<Int, Pair<Int, Int>>> {
        var colPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/levelRecords"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("levelRecords")
            colPath = colRef.path
            val snapshot = colRef.get().await()
            val result = mutableMapOf<Int, Pair<Int, Int>>()
            for (doc in snapshot.documents) {
                val data = doc.data ?: continue
                val levelId = (data["levelId"] as? Number)?.toInt() ?: continue
                val bestScore = (data["bestScore"] as? Number)?.toInt() ?: 0
                val stars = (data["stars"] as? Number)?.toInt()?.coerceIn(0, 3) ?: 0
                result[levelId] = Pair(bestScore, stars)
            }
            Result.success(result)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes the authenticated user's cloud backup, per-level records,
     * and anonymized leaderboard entry to comply with Google Play account/data deletion policies.
     */
    suspend fun deleteAllUserCloudData(): Result<Unit> {
        var activePath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userDocRef = db.collection("users").document(uid)
            val levelRecordsCol = userDocRef.collection("levelRecords")

            // 1. Delete subcollection records first
            activePath = levelRecordsCol.path
            val levelDocs = levelRecordsCol.get().await()
            for (doc in levelDocs.documents) {
                activePath = doc.reference.path
                doc.reference.delete().await()
            }

            // 2. Delete private profile document
            activePath = userDocRef.path
            userDocRef.delete().await()

            // 3. Delete anonymized leaderboard entry
            val leaderRef = db.collection("leaderboard").document(uid)
            activePath = leaderRef.path
            leaderRef.delete().await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, activePath)
            Result.failure(e)
        }
    }
}
