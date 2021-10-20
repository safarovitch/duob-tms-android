package tj.abad.duobtms.data.local.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStoreManager(private val context: Context) {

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
            if (key == IS_USER_LOGGED_IN && this == null) {
                responseFunc.invoke(false as T)
            }
            responseFunc.invoke(this)
        }
    }

    val userToken: Flow<String> = context.datastore.data.map { preferences ->
        preferences[USER_JWT].toString()
    }

    val userId: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("user_id")]!!
    }

    val warehouseId: Flow<Long> = context.datastore.data.map {
        it[USER_WAREHOUSE_ID] ?: 0L
    }

    val constantsLastPoint: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("constants_last_point")] ?: 0L
    }

    val roadLastPoint: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("road_last_point")] ?: 0L
    }

    val applicationLastPoint: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("application_last_point")] ?: 0L
    }

    val incomeLastPoint: Flow<Long> = context.datastore.data.map {
        it[longPreferencesKey("income_last_point")] ?: 0L
    }

    val isUserLoggedIn: Flow<Boolean> = context.datastore.data.map { preferences ->
        preferences[IS_USER_LOGGED_IN] ?: false
    }

    val userName: Flow<String> = context.datastore.data.map { preferences ->
        preferences[USER_NAME] ?: "DuobTMS"
    }

    val userImageUrl: Flow<String> = context.datastore.data.map { preferences ->
        preferences[USER_IMAGE_URL] ?: ""
    }


    companion object {
        const val APP_STORE = "settings"
        val IS_USER_LOGGED_IN = booleanPreferencesKey("isUserLoggedIn")
        val USER_JWT = stringPreferencesKey("token")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_IMAGE_URL = stringPreferencesKey("user_image")
        val USER_WAREHOUSE_ID = longPreferencesKey("user_warehouse_id")
    }
}

