package tj.abad.duobtms.data.repository

import android.content.Context
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first
import tj.abad.duobtms.data.local.db.AppDatabase
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.remote.api.ConstantApi
import tj.abad.duobtms.data.remote.model.*

open class ConstantRepository(
    private val api: ConstantApi,
    private val db: AppDatabase,
    private val dataStoreManager: DataStoreManager,
    private val context: Context
) {

    suspend fun syncConstants() {
        dataStoreManager.storeValue(DataStoreManager.IS_LOADING, true)
        val lastPoint = dataStoreManager.constantsLastPoint.first()
        var newLastPoint = 0L

        val clients = getNewClients(lastPoint)
        if (clients.isNotEmpty() && newLastPoint < clients.last().syncDate) newLastPoint =
            clients.last().syncDate
        val cargoTypes = getNewCargoTypes(lastPoint)
        if (cargoTypes.isNotEmpty() && newLastPoint < cargoTypes.last().syncDate) newLastPoint =
            cargoTypes.last().syncDate
        val customsCodes = getNewCustomCodes(lastPoint)
        if (customsCodes.isNotEmpty() && newLastPoint < customsCodes.last().syncDate) newLastPoint =
            customsCodes.last().syncDate
//            getNewEmployees(lastPoint) //enable if there is need of employee
        val products = getNewProducts(lastPoint)
        if (products.isNotEmpty() && newLastPoint < products.last().syncDate) newLastPoint =
            products.last().syncDate
        val providers = getNewProviders(lastPoint)
        if (providers.isNotEmpty() && newLastPoint < providers.last().syncDate) newLastPoint =
            providers.last().syncDate
        val tariffs = getNewTariffs(lastPoint)
        if (tariffs.isNotEmpty() && newLastPoint < tariffs.last().syncDate) newLastPoint =
            tariffs.last().syncDate
        val warehouses = getNewWarehouses(lastPoint)
        if (warehouses.isNotEmpty() && newLastPoint < warehouses.last().syncDate) newLastPoint =
            warehouses.last().syncDate

        val cargoStorage = getNewCargoStorages(lastPoint)
        if (cargoStorage.isNotEmpty() && newLastPoint < cargoStorage.last().syncDate) newLastPoint =
            cargoStorage.last().syncDate

        dataStoreManager.storeValue(
            longPreferencesKey("constants_last_point"),
            newLastPoint
        )
        dataStoreManager.storeValue(DataStoreManager.IS_LOADING, false)
        db.cargoStorageDao().deleteArchived()
    }

    private suspend fun getNewClients(lastPoint: Long): List<Client> {
        val clients = api.getClients(lastPoint)
        db.clientDao().insertAll(clients.map { it.toEntity() })
        return clients
    }

    private suspend fun getNewProviders(lastPoint: Long): List<Provider> {
        val providers = api.getProviders(lastPoint)
        android.util.Log.d("ConstantRepository", "getNewProviders: Fetched ${providers.size} providers from server (lastPoint=$lastPoint)")
        if (providers.isNotEmpty()) {
            val inserted = db.providerDao().insertAll(providers.map { it.toEntity() })
            android.util.Log.d("ConstantRepository", "getNewProviders: Inserted ${inserted.size} providers into database")
        }
        return providers
    }

    private suspend fun getNewProducts(lastPoint: Long): List<Product> {
        val products = api.getProducts(lastPoint)
        db.productDao().insertAll(products.map { it.toEntity() })
        return products
    }

    private suspend fun getNewWarehouses(lastPoint: Long): List<Warehouse> {
        val warehouses = api.getWarehouses(lastPoint)
        db.warehouseDao().insertAll(warehouses.map { it.toEntity() })
        return warehouses
    }

    private suspend fun getNewCargoStorages(lastPoint: Long): List<CargoStorage> {
        val storages = api.getCargoStorage(lastPoint)
        db.cargoStorageDao().insertAll(storages.map { it.toEntity() })
        return storages
    }

    private suspend fun getNewCargoTypes(lastPoint: Long): List<CargoType> {
        val cargoTypes = api.getCargoTypes(lastPoint)
        db.cargoTypeDao().insertAll(cargoTypes.map { it.toEntity() })
        return cargoTypes
    }

    private suspend fun getNewTariffs(lastPoint: Long): List<Tariff> {
        val tariffs = api.getTariffs(lastPoint)
        db.tariffDao().insertAll(tariffs.map { it.toEntity() })
        return tariffs
    }

    private suspend fun getNewCustomCodes(lastPoint: Long): List<CustomsCode> {
        val customsCodes = api.getCustomsCodes(lastPoint)
        db.customsCodeDao().insertAll(customsCodes.map { it.toEntity() })
        return customsCodes
    }

    private suspend fun getNewEmployees(lastPoint: Long): List<Employee> {
        val employees = api.getEmployees(lastPoint)
        db.employeeDao().insertAll(employees.map { it.toEntity() })
        return employees
    }


    suspend fun getClientList(code: String): List<Client> {
        return db.clientDao().getAll(code).map { it.toDto() }
    }

    suspend fun getProviderList(code: String): List<Provider> {
        // Debug: Check total count first
        val totalCount = db.providerDao().getCount()
        android.util.Log.d("ConstantRepository", "getProviderList: Total providers in DB (deleted=0): $totalCount")
        
        // If code is "%%" (match all), use the simpler query without filter
        val entities = if (code == "%%") {
            android.util.Log.d("ConstantRepository", "getProviderList: Using getAll() without filter for '%%'")
            db.providerDao().getAll()
        } else {
            db.providerDao().getAll(code)
        }
        
        val providers = entities.map { it.toDto() }
        android.util.Log.d("ConstantRepository", "getProviderList: code='$code', found ${providers.size} providers")
        
        return providers
    }

    suspend fun getCargoTypesList(): List<CargoType> {
        return db.cargoTypeDao().getAll().map { it.toDto() }
    }

    suspend fun getProductList(title: String): List<Product> {
        return db.productDao().getAll(title).map { it.toDto() }
    }

    suspend fun getTariffList(): List<Tariff> {
        return db.tariffDao().getAll().map { it.toDto() }
    }

    suspend fun getCustomsCodeList(): List<CustomsCode> {
        return db.customsCodeDao().getAll().map { it.toDto() }
    }

    suspend fun getWarehouseList(): List<Warehouse> {
        return db.warehouseDao().getAll().map { it.toDto() }
    }
}