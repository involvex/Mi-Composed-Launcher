package com.micomposed.launcher.data.icons

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.iconOverrideDataStore by preferencesDataStore("icon_overrides")

@Singleton
class IconOverrideStore
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        suspend fun getOverride(componentKey: String): String? {
            val key = stringPreferencesKey(componentKey)
            return context.iconOverrideDataStore.data.map { it[key] }.first()
        }

        suspend fun setOverride(
            componentKey: String,
            uri: String,
        ) {
            val key = stringPreferencesKey(componentKey)
            context.iconOverrideDataStore.edit { it[key] = uri }
        }

        suspend fun clearOverride(componentKey: String) {
            val key = stringPreferencesKey(componentKey)
            context.iconOverrideDataStore.edit { it.remove(key) }
        }
    }
