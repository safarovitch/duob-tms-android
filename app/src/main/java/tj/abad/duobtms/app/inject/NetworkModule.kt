package tj.abad.duobtms.app.inject

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.runBlocking
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import tj.abad.duobtms.BuildConfig
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.*
import tj.abad.duobtms.ui.model.BASE_URL
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(@ApplicationContext context: Context, dataStoreManager: DataStoreManager): OkHttpClient =
        OkHttpClient.Builder()
            .apply {
                if (!BuildConfig.DEBUG) return@apply
                addInterceptor(
                    HttpLoggingInterceptor { Timber.tag("OkHttp##\t").d(it) }
                        .apply { level = HttpLoggingInterceptor.Level.BODY }
                )
            }
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .cache(Cache(context.cacheDir, 5L * 1024 * 1024))
            .addInterceptor { forceCache(it, getT(dataStoreManager), dataStoreManager) }
            .build()

    private fun forceCache(it: Interceptor.Chain, token: String, dataStoreManager: DataStoreManager): Response {
        val request = it.request().newBuilder().header(
            "Authorization",
            "Bearer $token"
        ).build()
        val response = it.proceed(if (token.length > 10) request else it.request())
        if (response.code == 401) {
            runBlocking(Dispatchers.IO) {
                dataStoreManager.storeValue(DataStoreManager.IS_USER_LOGGED_IN, false)
                dataStoreManager.storeValue(DataStoreManager.USER_JWT, "")
                dataStoreManager.storeValue(DataStoreManager.USER_NAME, "")
                dataStoreManager.storeValue(DataStoreManager.USER_WAREHOUSE_ID, 0L)
                dataStoreManager.storeValue(DataStoreManager.USER_ID, 0L)
            }
        }
        Timber.d("provideOkHttpClient: response: $response")
        Timber.i("provideOkHttpClient: cacheControl: ${response.cacheControl}")
        Timber.i("provideOkHttpClient: networkResponse: ${response.networkResponse}")
        return response
    }

    private fun getT(dataStoreManager: DataStoreManager): String {
        var token = ""
        runBlocking(Dispatchers.IO) {
            token = dataStoreManager.userToken.first()
        }
        return token
    }

    @Provides
    @Singleton
    fun provideRetrofitBuilder(okHttpClient: OkHttpClient): Retrofit.Builder =
        Retrofit.Builder()
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BASE_URL)

    @Provides
    @Singleton
    fun provideIncomeApi(retrofit: Retrofit.Builder): IncomeApi =
        retrofit.build().create(IncomeApi::class.java)

    @Provides
    @Singleton
    fun provideConstantApi(retrofit: Retrofit.Builder): ConstantApi =
        retrofit.build().create(ConstantApi::class.java)

    @Provides
    @Singleton
    fun provideRoadApi(retrofit: Retrofit.Builder): RoadApi =
        retrofit.build().create(RoadApi::class.java)

    @Provides
    @Singleton
    fun provideApplicationApi(retrofit: Retrofit.Builder): ApplicationApi =
        retrofit.build().create(ApplicationApi::class.java)

    @Provides
    @Singleton
    fun provideLoginApi(retrofit: Retrofit.Builder): LoginApi =
        retrofit.build().create(LoginApi::class.java)
}