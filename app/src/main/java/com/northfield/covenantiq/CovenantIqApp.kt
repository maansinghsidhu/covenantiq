package com.northfield.covenantiq

import android.app.Application
import com.northfield.covenantiq.data.CovenantRepository
import com.northfield.covenantiq.data.ai.FineCrossExaminerRepository
import com.northfield.covenantiq.data.billing.PlayBillingManager
import com.northfield.covenantiq.data.export.PdfPacketGenerator
import com.northfield.covenantiq.data.local.CovenantDatabase
import com.northfield.covenantiq.data.preferences.UserPreferencesRepository
import com.northfield.covenantiq.data.sync.CloudBinderSyncRepository

class CovenantIqApp : Application() {

    val database: CovenantDatabase by lazy { CovenantDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val billingManager: PlayBillingManager by lazy { PlayBillingManager(this, preferencesRepository) }
    val fineCrossExaminerRepository: FineCrossExaminerRepository by lazy { FineCrossExaminerRepository(this) }
    val cloudSyncRepository: CloudBinderSyncRepository by lazy {
        CloudBinderSyncRepository(this, preferencesRepository)
    }
    val pdfPacketGenerator: PdfPacketGenerator by lazy { PdfPacketGenerator(this) }
    val covenantRepository: CovenantRepository by lazy {
        CovenantRepository(this, database.covenantDao())
    }

    override fun onCreate() {
        super.onCreate()
        billingManager.startConnection()
    }
}
