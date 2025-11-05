package tj.abad.duobtms.data.cache

import android.util.LruCache
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.remote.model.CargoStorage
import tj.abad.duobtms.data.remote.model.Product
import tj.abad.duobtms.data.remote.model.Provider
import tj.abad.duobtms.data.remote.model.CustomsCode
import tj.abad.duobtms.data.remote.model.Tariff
import tj.abad.duobtms.data.remote.model.Employee
import tj.abad.duobtms.data.remote.model.Warehouse
import tj.abad.duobtms.data.remote.model.CargoType
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CacheManager @Inject constructor() {
    
    // Cache for clients - most frequently accessed
    private val clientCache = LruCache<String, Client>(50)
    
    // Cache for products - frequently accessed
    private val productCache = LruCache<String, Product>(100)
    
    // Cache for cargo storages - frequently accessed
    private val cargoStorageCache = LruCache<String, CargoStorage>(30)
    
    // Cache for providers - less frequently accessed
    private val providerCache = LruCache<String, Provider>(50)
    
    // Cache for customs codes - less frequently accessed
    private val customsCodeCache = LruCache<String, CustomsCode>(100)
    
    // Cache for tariffs - less frequently accessed
    private val tariffCache = LruCache<String, Tariff>(30)
    
    // Cache for employees - less frequently accessed
    private val employeeCache = LruCache<String, Employee>(50)
    
    // Cache for warehouses - rarely changes
    private val warehouseCache = LruCache<String, Warehouse>(10)
    
    // Cache for cargo types - rarely changes
    private val cargoTypeCache = LruCache<String, CargoType>(20)
    
    // Cache for lists - store frequently accessed lists
    val listCache = ConcurrentHashMap<String, Any>()
    
    // Client cache methods
    fun getClient(id: Long): Client? = clientCache.get("client_$id")
    fun putClient(client: Client) = clientCache.put("client_${client.id}", client)
    fun getClients(search: String): List<Client>? = listCache.get("clients_$search") as? List<Client>
    fun putClients(search: String, clients: List<Client>) = listCache.put("clients_$search", clients)
    
    // Product cache methods
    fun getProduct(id: Long): Product? = productCache.get("product_$id")
    fun putProduct(product: Product) = productCache.put("product_${product.id}", product)
    fun getProducts(search: String): List<Product>? = listCache.get("products_$search") as? List<Product>
    fun putProducts(search: String, products: List<Product>) = listCache.put("products_$search", products)
    
    // Cargo storage cache methods
    fun getCargoStorage(id: Long): CargoStorage? = cargoStorageCache.get("cargo_storage_$id")
    fun putCargoStorage(cargoStorage: CargoStorage) = cargoStorageCache.put("cargo_storage_${cargoStorage.id}", cargoStorage)
    fun getCargoStorages(): List<CargoStorage>? = listCache.get("cargo_storages") as? List<CargoStorage>
    fun putCargoStorages(cargoStorages: List<CargoStorage>) = listCache.put("cargo_storages", cargoStorages)
    
    // Provider cache methods
    fun getProvider(id: Long): Provider? = providerCache.get("provider_$id")
    fun putProvider(provider: Provider) = providerCache.put("provider_${provider.id}", provider)
    fun getProviders(): List<Provider>? = listCache.get("providers") as? List<Provider>
    fun putProviders(providers: List<Provider>) = listCache.put("providers", providers)
    
    // Customs code cache methods
    fun getCustomsCode(id: Long): CustomsCode? = customsCodeCache.get("customs_code_$id")
    fun putCustomsCode(customsCode: CustomsCode) = customsCodeCache.put("customs_code_${customsCode.id}", customsCode)
    fun getCustomsCodes(): List<CustomsCode>? = listCache.get("customs_codes") as? List<CustomsCode>
    fun putCustomsCodes(customsCodes: List<CustomsCode>) = listCache.put("customs_codes", customsCodes)
    
    // Tariff cache methods
    fun getTariff(id: Long): Tariff? = tariffCache.get("tariff_$id")
    fun putTariff(tariff: Tariff) = tariffCache.put("tariff_${tariff.id}", tariff)
    fun getTariffs(): List<Tariff>? = listCache.get("tariffs") as? List<Tariff>
    fun putTariffs(tariffs: List<Tariff>) = listCache.put("tariffs", tariffs)
    
    // Employee cache methods
    fun getEmployee(id: Long): Employee? = employeeCache.get("employee_$id")
    fun putEmployee(employee: Employee) = employeeCache.put("employee_${employee.id}", employee)
    fun getEmployees(): List<Employee>? = listCache.get("employees") as? List<Employee>
    fun putEmployees(employees: List<Employee>) = listCache.put("employees", employees)
    
    // Warehouse cache methods
    fun getWarehouse(id: Long): Warehouse? = warehouseCache.get("warehouse_$id")
    fun putWarehouse(warehouse: Warehouse) = warehouseCache.put("warehouse_${warehouse.id}", warehouse)
    fun getWarehouses(): List<Warehouse>? = listCache.get("warehouses") as? List<Warehouse>
    fun putWarehouses(warehouses: List<Warehouse>) = listCache.put("warehouses", warehouses)
    
    // Cargo type cache methods
    fun getCargoType(id: Long): CargoType? = cargoTypeCache.get("cargo_type_$id")
    fun putCargoType(cargoType: CargoType) = cargoTypeCache.put("cargo_type_${cargoType.id}", cargoType)
    fun getCargoTypes(): List<CargoType>? = listCache.get("cargo_types") as? List<CargoType>
    fun putCargoTypes(cargoTypes: List<CargoType>) = listCache.put("cargo_types", cargoTypes)
    
    // Clear specific cache
    fun clearClientCache() {
        clientCache.evictAll()
        listCache.keys.removeAll { it.startsWith("clients_") }
    }
    
    fun clearProductCache() {
        productCache.evictAll()
        listCache.keys.removeAll { it.startsWith("products_") }
    }
    
    fun clearCargoStorageCache() {
        cargoStorageCache.evictAll()
        listCache.remove("cargo_storages")
    }
    
    // Clear all caches
    fun clearAllCaches() {
        clientCache.evictAll()
        productCache.evictAll()
        cargoStorageCache.evictAll()
        providerCache.evictAll()
        customsCodeCache.evictAll()
        tariffCache.evictAll()
        employeeCache.evictAll()
        warehouseCache.evictAll()
        cargoTypeCache.evictAll()
        listCache.clear()
    }
    
    // Get cache statistics
    fun getCacheStats(): Map<String, Int> {
        return mapOf(
            "clientCache" to clientCache.size(),
            "productCache" to productCache.size(),
            "cargoStorageCache" to cargoStorageCache.size(),
            "providerCache" to providerCache.size(),
            "customsCodeCache" to customsCodeCache.size(),
            "tariffCache" to tariffCache.size(),
            "employeeCache" to employeeCache.size(),
            "warehouseCache" to warehouseCache.size(),
            "cargoTypeCache" to cargoTypeCache.size(),
            "listCache" to listCache.size
        )
    }
}
