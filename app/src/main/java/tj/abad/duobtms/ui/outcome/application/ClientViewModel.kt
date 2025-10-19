package tj.abad.duobtms.ui.outcome.application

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

    init {
        getAllClients("%%")
    }

    fun getAllClients(search: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                applicationRepository.getClients(search)
            }
            clients.postValue(result)
        }
    }

    suspend fun returnNewClients(search: String): List<Client> {
        return withContext(Dispatchers.IO) {
            applicationRepository.getClients(search)
        }
    }
}