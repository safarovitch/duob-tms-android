package tj.abad.duobtms.data.local.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

class DataStoreManager @Inject constructor(@ApplicationContext private val context: Context) {

    private val Context.datastore by preferencesDataStore(APP_STORE)
    private suspend fun <T> DataStore<Preferences>.getFromLocalStorage(
        PreferencesKey: Preferences.Key<T>, func: T.() -> Unit
    ) {
        data
            .catch {
                if (it is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw it
                }
            }
            .map {
                it[PreferencesKey]
            }
            .collect {
                it?.let { func.invoke(it as T) }
            }
    }

    suspend fun <T> storeValue(key: Preferences.Key<T>, value: T) {
        context.datastore.edit {
            it[key] = value
        }
    }

    suspend fun <T> readValue(key: Preferences.Key<T>, responseFunc: T.() -> Unit) {
        context.datastore.getFromLocalStorage(key) {
            responseFunc.invoke(this)
        }
    }

    val userToken: Flow<String> = context.datastore.data.map { preferences ->
        preferences[stringPreferencesKey(USER_JWT)].toString()
    }

    val isUserLoggedIn: Flow<Boolean> = context.datastore.data.map { preferences ->
        preferences[stringPreferencesKey(IS_USER_LOGGED_IN)].toBoolean()
    }

    companion object {
        const val APP_STORE = "settings"
        const val IS_USER_LOGGED_IN = "isUserLoggedIn"
        const val USER_JWT = "token"
    }
}