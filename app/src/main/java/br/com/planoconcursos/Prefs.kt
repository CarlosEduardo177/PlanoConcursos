package br.com.planoconcursos

import android.content.Context
import android.content.res.Configuration
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Locale

val Context.dataStore by preferencesDataStore("prefs")
val LANG = stringPreferencesKey("lang")
val VOLUME = floatPreferencesKey("volume")
val ASKED = booleanPreferencesKey("asked")

fun Context.prefsNow(): Preferences = runBlocking { dataStore.data.first() }

fun <T> Context.savePref(key: Preferences.Key<T>, value: T) {
    runBlocking { dataStore.edit { it[key] = value } }
}

fun Context.localized(): Context {
    val config = Configuration(resources.configuration)
    config.setLocale(Locale.forLanguageTag(prefsNow()[LANG] ?: "pt-BR"))
    return createConfigurationContext(config)
}
