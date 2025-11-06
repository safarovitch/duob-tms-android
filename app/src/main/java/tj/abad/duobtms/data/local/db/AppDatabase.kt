package tj.abad.duobtms.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import tj.abad.duobtms.data.local.db.AppDatabase.Companion.DB_VERSION
import tj.abad.duobtms.data.local.model.*

@Database(
    entities = [
        ProductEntity::class,
        WarehouseEntity::class,
        CustomsCodeEntity::class,
        ProviderEntity::class,
        TariffEntity::class,
        EmployeeEntity::class,
        ClientEntity::class,
        IncomeCargoEntity::class,
        CargoTypeEntity::class,
        CargoEntity::class,
        RoadEntity::class,
        ApplicationEntity::class,
        CargoStorageEntity::class
    ],
    version = DB_VERSION,
    exportSchema = false
)
@TypeConverters(DateTypeConverter::class, SyncStatusTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        const val DB_VERSION = 4
        const val NAME = "duobtms.db"
    }

    abstract fun productDao(): ProductDao
    abstract fun warehouseDao(): WarehouseDao
    abstract fun cargoTypeDao(): CargoTypeDao
    abstract fun providerDao(): ProviderDao
    abstract fun clientDao(): ClientDao
    abstract fun customsCodeDao(): CustomsCodeDao
    abstract fun tariffDao(): TariffDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun incomeCargoWithCargosDao(): IncomeCargoWithCargosDao
    abstract fun cargoDao(): CargoDao
    abstract fun roadDao(): RoadDao
    abstract fun applicationDao(): ApplicationDao
    abstract fun cargoStorageDao(): CargoStorageDao
}
