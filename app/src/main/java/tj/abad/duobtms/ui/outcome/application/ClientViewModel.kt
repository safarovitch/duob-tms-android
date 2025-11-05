package tj.abad.duobtms.ui.outcome.application

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ClientViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository
): ViewModel() {
    val clients = MutableLiveData<List<Client>>(listOf())
    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        getAllClients("%%")
    }

    fun getAllClients(search: String) {
        viewModelScope.launch {
            _isLoading.postValue(true)
            val result = withContext(Dispatchers.IO) {
                applicationRepository.getClients(search)
            }
            clients.postValue(result)
            _isLoading.postValue(false)
        }
    }

    suspend fun returnNewClients(search: String): List<Client> {
        return withContext(Dispatchers.IO) {
            applicationRepository.getClients(search)
        }
    }
    
    fun checkAndSyncIfEmpty() {
        viewModelScope.launch {
            val currentClients = clients.value
            if (currentClients.isNullOrEmpty()) {
                // If no clients, try to sync constants first
                _isLoading.postValue(true)
                try {
                    // This would need to be injected, but for now we'll just show loading
                    // The user will need to manually sync from home screen
                } catch (e: Exception) {
                    // Handle error
                } finally {
                    _isLoading.postValue(false)
                }
            }
        }
    }
}