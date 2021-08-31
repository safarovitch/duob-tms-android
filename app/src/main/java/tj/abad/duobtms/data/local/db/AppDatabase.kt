/*
 * Copyright 2021 shinhyo
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package tj.abad.duobtms.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import tj.abad.duobtms.data.local.db.AppDatabase.Companion.DB_VERSION
import tj.abad.duobtms.data.local.model.*
import java.security.Provider

@Database(
    entities = [
        ProductEntity::class,
        WarehouseEntity::class,
        CustomsCodeEntity::class,
        Provider::class,
        TariffEntity::class,
        EmployeeEntity::class,
        ClientEntity::class,
        IncomeCargoEntity::class,
        CargoTypeEntity::class
    ],
    version = DB_VERSION,
    exportSchema = false
)
@TypeConverters(DateTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {
    companion object {
        const val DB_VERSION = 1
        const val NAME = "app.db"
    }

    abstract fun productDao(): ProductDao
    abstract fun warehouseDao(): WarehouseDao
    abstract fun cargoTypeDao(): CargoTypeDao
    abstract fun providerDao(): ProviderDao
    abstract fun customsCodeDao(): CustomsCodeDao
    abstract fun tariffDao(): TariffDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun incomeCargoWithCargosDao(): IncomeCargoWithCargosDao
}
