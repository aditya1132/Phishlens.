package com.phishlens.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.phishlens.app.data.local.GuardianAlertLogEntity
import com.phishlens.app.data.local.GuardianContactEntity
import com.phishlens.app.data.local.GuardianDao
import com.phishlens.app.model.GuardianAlertLog
import com.phishlens.app.model.GuardianContact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GuardianRepository(
    private val dao: GuardianDao,
    context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("phishlens_guardian_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_GUARDIAN_MODE_ENABLED = "guardian_mode_enabled"
        private const val KEY_REVERSE_MODE_ACTIVE = "reverse_mode_active"
        private const val KEY_PROTECTED_PERSON_NAME = "protected_person_name"
    }

    fun isGuardianModeEnabled(): Boolean {
        return prefs.getBoolean(KEY_GUARDIAN_MODE_ENABLED, false)
    }

    fun setGuardianModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GUARDIAN_MODE_ENABLED, enabled).apply()
    }

    fun isReverseModeActive(): Boolean {
        return prefs.getBoolean(KEY_REVERSE_MODE_ACTIVE, false)
    }

    fun setReverseModeActive(active: Boolean, protectedPersonName: String = "") {
        prefs.edit()
            .putBoolean(KEY_REVERSE_MODE_ACTIVE, active)
            .putString(KEY_PROTECTED_PERSON_NAME, protectedPersonName)
            .apply()
    }

    fun getProtectedPersonName(): String {
        return prefs.getString(KEY_PROTECTED_PERSON_NAME, "") ?: ""
    }

    val allGuardians: Flow<List<GuardianContact>> = dao.getAllGuardians().map { entities ->
        entities.map { it.toModel() }
    }

    val activeGuardians: Flow<List<GuardianContact>> = dao.getActiveGuardians().map { entities ->
        entities.map { it.toModel() }
    }

    val allAlertLogs: Flow<List<GuardianAlertLog>> = dao.getAllAlertLogs().map { entities ->
        entities.map { it.toModel() }
    }

    suspend fun addGuardian(contact: GuardianContact) {
        dao.insertGuardian(contact.toEntity())
    }

    suspend fun updateGuardian(contact: GuardianContact) {
        dao.updateGuardian(contact.toEntity())
    }

    suspend fun setGuardianEnabled(id: String, isEnabled: Boolean) {
        dao.setGuardianEnabled(id, isEnabled)
    }

    suspend fun deleteGuardian(id: String) {
        dao.deleteGuardianById(id)
    }

    suspend fun logAlert(log: GuardianAlertLog) {
        dao.insertAlertLog(log.toEntity())
    }

    suspend fun clearAlertLogs() {
        dao.clearAllAlertLogs()
    }

    private fun GuardianContactEntity.toModel(): GuardianContact = GuardianContact(
        id = id,
        name = name,
        phoneNumber = phoneNumber,
        isEnabled = isEnabled,
        relationshipLabel = relationshipLabel,
        addedTimestamp = addedTimestamp
    )

    private fun GuardianContact.toEntity(): GuardianContactEntity = GuardianContactEntity(
        id = id,
        name = name,
        phoneNumber = phoneNumber,
        isEnabled = isEnabled,
        relationshipLabel = relationshipLabel,
        addedTimestamp = addedTimestamp
    )

    private fun GuardianAlertLogEntity.toModel(): GuardianAlertLog = GuardianAlertLog(
        id = id,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        threatCategory = threatCategory,
        verdictLevel = verdictLevel,
        alertTextSummary = alertTextSummary,
        timestamp = timestamp
    )

    private fun GuardianAlertLog.toEntity(): GuardianAlertLogEntity = GuardianAlertLogEntity(
        id = id,
        recipientName = recipientName,
        recipientPhone = recipientPhone,
        threatCategory = threatCategory,
        verdictLevel = verdictLevel,
        alertTextSummary = alertTextSummary,
        timestamp = timestamp
    )
}
