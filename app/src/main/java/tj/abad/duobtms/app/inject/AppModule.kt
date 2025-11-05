package tj.abad.duobtms.app.inject

import android.content.Context
import androidx.room.Room
import com.android.decode.BarcodeManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import tj.abad.duobtms.data.cache.CacheManager
import tj.abad.duobtms.data.local.db.*
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.device.PrinterBtBinder
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext appContext: Context): AppDatabase {
        return Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            AppDatabase.NAME
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideCacheManager(): CacheManager {
        return CacheManager()
    }

    @[Provides Singleton]
    fun provideWarehouseDao(appDatabase: AppDatabase): WarehouseDao = appDatabase.warehouseDao()

    @[Provides Singleton]
    fun provideProductDao(appDatabase: AppDatabase): ProductDao = appDatabase.productDao()

    @[Provides Singleton]
    fun provideProviderDao(appDatabase: AppDatabase): ProviderDao = appDatabase.providerDao()

    @[Provides Singleton]
    fun provideCargoTypeDao(appDatabase: AppDatabase): CargoTypeDao = appDatabase.cargoTypeDao()

    @[Provides Singleton]
    fun provideCustomsCodeDao(appDatabase: AppDatabase): CustomsCodeDao = appDatabase.customsCodeDao()

    @[Provides Singleton]
    fun provideTariffDao(appDatabase: AppDatabase): TariffDao = appDatabase.tariffDao()

    @[Provides Singleton]
    fun provideEmployeeDao(appDatabase: AppDatabase): EmployeeDao = appDatabase.employeeDao()

    @[Provides Singleton]
    fun cargoStorageDao(appDatabase: AppDatabase): CargoStorageDao = appDatabase.cargoStorageDao()

    @[Provides Singleton]
    fun provideCargoDao(appDatabase: AppDatabase): CargoDao = appDatabase.cargoDao()

    @[Provides Singleton]
    fun provideApplicationDao(appDatabase: AppDatabase): ApplicationDao = appDatabase.applicationDao()

    @[Provides Singleton]
    fun provideIncomeCargoWithCargosDao(appDatabase: AppDatabase): IncomeCargoWithCargosDao = appDatabase.incomeCargoWithCargosDao()

    @Provides
    @Singleton
    fun provideDataStoreManager(@ApplicationContext context: Context): DataStoreManager = DataStoreManager(context)

    @Provides
    @Singleton
    fun providePrinterBtBinder(@ApplicationContext context: Context): PrinterBtBinder = PrinterBtBinder(context)

}
