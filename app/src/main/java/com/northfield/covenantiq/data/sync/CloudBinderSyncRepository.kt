package com.northfield.covenantiq.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.covenantiq.BuildConfig
import com.northfield.covenantiq.R
import com.northfield.covenantiq.data.preferences.UserPreferencesRepository
import com.northfield.covenantiq.domain.model.CcrSection
import com.northfield.covenantiq.domain.model.CloudAccountState
import com.northfield.covenantiq.domain.model.ComplianceCase
import com.northfield.covenantiq.domain.model.PropertyBinder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class CloudBinderSyncRepository(
    private val context: Context,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val mutableAccount = MutableStateFlow(CloudAccountState())
    val accountState: StateFlow<CloudAccountState> = mutableAccount.asStateFlow()

    private fun isFirebaseInitialized(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            val auth = FirebaseAuth.getInstance()
            auth.setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            auth
        }.getOrNull()
    }

    private fun namedFirestore(): FirebaseFirestore? {
        if (!isFirebaseInitialized()) return null
        return runCatching {
            FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }

    suspend fun refreshAuthState() = withContext(Dispatchers.IO) {
        val prefs = prefsRepo.getSnapshot()
        val auth = tenantAuth()
        val user = auth?.currentUser
        mutableAccount.value = CloudAccountState(
            isAvailable = auth != null,
            isSignedIn = user != null,
            displayName = user?.displayName,
            email = user?.email,
            uid = user?.uid,
            lastSyncEpochMs = prefs.lastCloudSyncEpochMs,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<CloudAccountState> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
            ?: return@withContext Result.failure(IllegalStateException("Firebase not configured in this build"))

        return@withContext runCatching {
            val webClientIdRes = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName,
            )
            val serverClientId = if (webClientIdRes != 0) context.getString(webClientIdRes) else ""
            if (serverClientId.isBlank()) {
                error(context.getString(R.string.feedback_sync_local_only))
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val response = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(response.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            auth.signInWithCredential(firebaseCred).await()
            refreshAuthState()
            mutableAccount.value
        }
    }

    suspend fun signOut() = withContext(Dispatchers.IO) {
        tenantAuth()?.signOut()
        refreshAuthState()
    }

    suspend fun syncBinderSnapshot(
        properties: List<PropertyBinder>,
        sections: List<CcrSection>,
        cases: List<ComplianceCase>,
    ): Result<Long> = withContext(Dispatchers.IO) {
        val auth = tenantAuth()
        val db = namedFirestore()
        val uid = auth?.currentUser?.uid
        if (auth == null || db == null || uid == null) {
            return@withContext Result.failure(IllegalStateException("Sign in to Google to enable cloud binder sync"))
        }

        return@withContext runCatching {
            val batch = db.batch()
            val userRoot = db.collection("users").document(uid)

            properties.take(25).forEach { prop ->
                val ref = userRoot.collection("records").document("hoa_documents")
                    .collection("items").document(prop.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to prop.id,
                        "name" to prop.name,
                        "cityState" to prop.cityState,
                        "strMinDays" to prop.strMinDays,
                        "petLimit" to prop.petLimit,
                        "evReadyFlag" to prop.evReadyFlag,
                        "maxDailyFineUsd" to prop.maxDailyFineUsd,
                    ),
                    SetOptions.merge(),
                )
            }

            sections.take(150).forEach { sec ->
                val ref = userRoot.collection("records").document("ccr_sections")
                    .collection("items").document(sec.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to sec.id,
                        "propertyId" to sec.propertyId,
                        "sectionCode" to sec.sectionCode,
                        "title" to sec.title,
                        "category" to sec.category.key,
                        "homeownerNote" to sec.homeownerNote,
                        "isBookmarked" to sec.isBookmarked,
                    ),
                    SetOptions.merge(),
                )
            }

            cases.take(50).forEach { item ->
                val ref = userRoot.collection("records").document("violation_cases")
                    .collection("items").document(item.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to item.id,
                        "propertyId" to item.propertyId,
                        "title" to item.title,
                        "citedSection" to item.citedSection,
                        "caseType" to item.caseType.name,
                        "cureWindowDays" to item.cureWindowDays,
                        "dailyFineUsd" to item.dailyFineUsd,
                    ),
                    SetOptions.merge(),
                )
            }

            batch.commit().await()
            val nowMs = System.currentTimeMillis()
            prefsRepo.setLastCloudSyncEpochMs(nowMs)
            mutableAccount.update { it.copy(lastSyncEpochMs = nowMs) }
            nowMs
        }
    }
}
