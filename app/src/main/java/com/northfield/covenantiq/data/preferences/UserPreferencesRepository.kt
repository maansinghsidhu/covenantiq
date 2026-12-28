package com.northfield.covenantiq.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.covenantiq.data.local.CovenantSampleCorpus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.covenantDataStore: DataStore<Preferences> by preferencesDataStore(name = "covenantiq_prefs")

data class UserPrefsSnapshot(
    val activePropertyId: String = CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
    val dynamicColorEnabled: Boolean = false,
    val proPreviewOverride: Boolean = false,
    val billingProActive: Boolean = false,
    val lastCloudSyncEpochMs: Long = 0L,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val activePropertyId = stringPreferencesKey("active_property_id")
        val dynamicColorEnabled = booleanPreferencesKey("dynamic_color_enabled")
        val proPreviewOverride = booleanPreferencesKey("pro_preview_override")
        val billingProActive = booleanPreferencesKey("billing_pro_active")
        val lastCloudSyncEpochMs = longPreferencesKey("last_cloud_sync_epoch_ms")
    }

    val prefsFlow: Flow<UserPrefsSnapshot> = context.covenantDataStore.data.map { prefs ->
        UserPrefsSnapshot(
            activePropertyId = prefs[Keys.activePropertyId] ?: CovenantSampleCorpus.DEFAULT_PROPERTY_ID,
            dynamicColorEnabled = prefs[Keys.dynamicColorEnabled] ?: false,
            proPreviewOverride = prefs[Keys.proPreviewOverride] ?: false,
            billingProActive = prefs[Keys.billingProActive] ?: false,
            lastCloudSyncEpochMs = prefs[Keys.lastCloudSyncEpochMs] ?: 0L,
        )
    }

    suspend fun getSnapshot(): UserPrefsSnapshot = withContext(Dispatchers.IO) {
        prefsFlow.first()
    }

    suspend fun setActivePropertyId(propertyId: String) = withContext(Dispatchers.IO) {
        context.covenantDataStore.edit { it[Keys.activePropertyId] = propertyId }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.covenantDataStore.edit { it[Keys.dynamicColorEnabled] = enabled }
    }

    suspend fun setProPreviewOverride(enabled: Boolean) = withContext(Dispatchers.IO) {
        context.covenantDataStore.edit { it[Keys.proPreviewOverride] = enabled }
    }

    suspend fun setBillingProActive(active: Boolean) = withContext(Dispatchers.IO) {
        context.covenantDataStore.edit { it[Keys.billingProActive] = active }
    }

    suspend fun setLastCloudSyncEpochMs(epochMs: Long) = withContext(Dispatchers.IO) {
        context.covenantDataStore.edit { it[Keys.lastCloudSyncEpochMs] = epochMs }
    }
}
