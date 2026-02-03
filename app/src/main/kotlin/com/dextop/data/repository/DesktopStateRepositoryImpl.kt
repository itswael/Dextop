package com.dextop.data.repository

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.dextop.data.local.DesktopPreferences
import com.dextop.domain.model.DesktopWindow
import com.dextop.domain.model.WindowContentType
import com.dextop.domain.model.WindowState
import com.dextop.domain.repository.DesktopStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of DesktopStateRepository using DataStore for persistence.
 */
@Singleton
class DesktopStateRepositoryImpl @Inject constructor(
    private val preferences: DesktopPreferences
) : DesktopStateRepository {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override suspend fun saveDesktopState(windows: List<DesktopWindow>) {
        val serializable = windows.map { it.toSerializable() }
        val jsonString = json.encodeToString(serializable)
        preferences.saveString(DesktopPreferences.KEY_DESKTOP_STATE, jsonString)
    }

    override suspend fun restoreDesktopState(): List<DesktopWindow> {
        val jsonString = preferences.getString(DesktopPreferences.KEY_DESKTOP_STATE)
        if (jsonString.isBlank()) return emptyList()

        return try {
            val serializable = json.decodeFromString<List<SerializableWindow>>(jsonString)
            serializable.map { it.toDesktopWindow() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun clearDesktopState() {
        preferences.remove(DesktopPreferences.KEY_DESKTOP_STATE)
    }

    override suspend fun savePreference(key: String, value: String) {
        preferences.saveString(key, value)
    }

    override suspend fun getPreference(key: String, defaultValue: String): String {
        return preferences.getString(key, defaultValue)
    }

    override fun observePreference(key: String): Flow<String?> {
        return preferences.observeString(key)
    }

    /**
     * Serializable representation of DesktopWindow.
     * Used for JSON encoding/decoding.
     */
    @Serializable
    private data class SerializableWindow(
        val id: String,
        val title: String,
        val packageName: String?,
        val positionX: Float,
        val positionY: Float,
        val sizeWidth: Float,
        val sizeHeight: Float,
        val state: String,
        val contentTypePackage: String?,
        val contentTypeClassName: String?
    )

    private fun DesktopWindow.toSerializable() = SerializableWindow(
        id = id,
        title = title,
        packageName = packageName,
        positionX = position.x,
        positionY = position.y,
        sizeWidth = size.width,
        sizeHeight = size.height,
        state = state.name,
        contentTypePackage = (contentType as? WindowContentType.Activity)?.packageName,
        contentTypeClassName = (contentType as? WindowContentType.Activity)?.className
    )

    private fun SerializableWindow.toDesktopWindow() = DesktopWindow(
        id = id,
        title = title,
        packageName = packageName,
        position = Offset(positionX, positionY),
        size = Size(sizeWidth, sizeHeight),
        state = WindowState.valueOf(state),
        contentType = if (contentTypePackage != null) {
            WindowContentType.Activity(contentTypePackage, contentTypeClassName)
        } else {
            WindowContentType.Custom("restored")
        }
    )
}
