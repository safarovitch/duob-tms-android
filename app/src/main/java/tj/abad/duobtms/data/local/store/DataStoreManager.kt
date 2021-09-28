package tj.abad.duobtms.data.local.store

import android.content.Context
import androidx.compose.runtime.key
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.absoluteValue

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
            if (key == booleanPreferencesKey(IS_USER_LOGGED_IN) && this == null) {
                responseFunc.invoke(false as T)
            }
            responseFunc.invoke(this)
        }
    }

    val userToken: Flow<String> = context.datastore.data.map { preferences ->
        preferences[stringPreferencesKey(USER_JWT)].toString()
    }

    val userId: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("user_id")]!!
    }
    val isUserLoggedIn: Flow<Boolean?> = context.datastore.data.map { preferences ->
        preferences[booleanPreferencesKey(IS_USER_LOGGED_IN)]
    }


    companion object {
        const val APP_STORE = "settings"
        const val IS_USER_LOGGED_IN = "isUserLoggedIn"
        const val USER_JWT = "token"
    }
}