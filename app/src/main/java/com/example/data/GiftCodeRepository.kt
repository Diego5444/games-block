package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest
import java.util.Locale

data class GiftCodeReward(
    val rewardCoins: Int = 0,
    val unlockAllRealms: Boolean = false,
    val unlockAllBlockStyles: Boolean = false,
    val unlockAllSkins: Boolean = false,
    val unlockAllLevels: Boolean = false,
    val bonusPowerUps: Int = 0,
    val rewardLabel: String = "Regalo especial"
)

sealed class GiftCodeRedeemResult {
    data class Success(val reward: GiftCodeReward) : GiftCodeRedeemResult()
    data class Error(val message: String) : GiftCodeRedeemResult()
}

private class GiftCodeUserException(message: String) : Exception(message)

/**
 * Zero-trust Firebase Firestore Gift Code repository.
 * Plaintext gift codes are NEVER stored inside the app.
 * Clients compute SHA-256(code.trim().uppercase()) and atomically redeem /giftCodes/{codeHash}.
 */
class GiftCodeRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    companion object {
        fun normalizeCode(raw: String): String = raw.trim().uppercase(Locale.ROOT)

        fun sha256Hex(rawCode: String): String {
            val normalized = normalizeCode(rawCode)
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(normalized.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }

    suspend fun redeemCode(rawCode: String): GiftCodeRedeemResult {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            return GiftCodeRedeemResult.Error(
                "Primero inicia sesión con Google en Récords para canjear códigos de regalo."
            )
        }
        val cleaned = normalizeCode(rawCode)
        if (cleaned.length < 6 || cleaned.length > 48) {
            return GiftCodeRedeemResult.Error("Introduce un código válido (entre 6 y 48 caracteres).")
        }

        val codeHash = sha256Hex(cleaned)
        val codeRef = db.collection("giftCodes").document(codeHash)
        val receiptRef = codeRef.collection("redemptions").document(uid)

        return try {
            val reward = db.runTransaction { tx ->
                val codeSnap = tx.get(codeRef)
                if (!codeSnap.exists()) {
                    throw GiftCodeUserException("Código inválido o no encontrado.")
                }

                val receiptSnap = tx.get(receiptRef)
                if (receiptSnap.exists()) {
                    throw GiftCodeUserException("Ya canjeaste este código anteriormente.")
                }

                val data = codeSnap.data ?: throw GiftCodeUserException("Código inválido.")
                val active = data["active"] as? Boolean ?: false
                val maxUses = (data["maxUses"] as? Number)?.toInt() ?: 0
                val usedCount = (data["usedCount"] as? Number)?.toInt() ?: 0

                if (!active || usedCount >= maxUses) {
                    throw GiftCodeUserException("Este código ya fue utilizado o expiró.")
                }

                val newUsed = usedCount + 1
                val stillActive = newUsed < maxUses

                tx.update(
                    codeRef,
                    mapOf(
                        "usedCount" to newUsed,
                        "active" to stillActive,
                        "lastRedeemedBy" to uid,
                        "lastRedeemedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    receiptRef,
                    mapOf(
                        "userId" to uid,
                        "codeHash" to codeHash,
                        "redeemedAt" to FieldValue.serverTimestamp()
                    )
                )

                GiftCodeReward(
                    rewardCoins = ((data["rewardCoins"] as? Number)?.toInt() ?: 0).coerceIn(0, 1_000_000),
                    unlockAllRealms = data["unlockAllRealms"] as? Boolean ?: false,
                    unlockAllBlockStyles = data["unlockAllBlockStyles"] as? Boolean ?: false,
                    unlockAllSkins = data["unlockAllSkins"] as? Boolean ?: false,
                    unlockAllLevels = data["unlockAllLevels"] as? Boolean ?: false,
                    bonusPowerUps = ((data["bonusPowerUps"] as? Number)?.toInt() ?: 0).coerceIn(0, 99),
                    rewardLabel = (data["rewardLabel"] as? String)?.takeIf { it.isNotBlank() }
                        ?: "Regalo especial"
                )
            }.await()

            GiftCodeRedeemResult.Success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GiftCodeUserException) {
            GiftCodeRedeemResult.Error(e.message ?: "No se pudo canjear el código.")
        } catch (e: FirebaseFirestoreException) {
            handleFirestoreError(e, OperationType.WRITE, codeRef.path)
            val msg = when (e.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "Este código no está disponible o ya fue utilizado."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Sin conexión a Internet. Inténtalo de nuevo."
                else -> "Error al validar el código. Inténtalo de nuevo."
            }
            GiftCodeRedeemResult.Error(msg)
        } catch (e: Exception) {
            val cause = generateSequence(e.cause) { it.cause }
                .filterIsInstance<GiftCodeUserException>()
                .firstOrNull()
            if (cause != null) {
                GiftCodeRedeemResult.Error(cause.message ?: "No se pudo canjear el código.")
            } else {
                handleFirestoreError(e, OperationType.WRITE, codeRef.path)
                GiftCodeRedeemResult.Error("No se pudo conectar con Firebase. Inténtalo de nuevo.")
            }
        }
    }
}
