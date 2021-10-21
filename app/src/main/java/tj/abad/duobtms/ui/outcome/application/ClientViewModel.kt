package tj.abad.duobtms.ui.outcome.application

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.remote.model.Client
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ClientViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository
): ViewModel() {
    val clients = MutableLiveData<List<Client>>(listOf())

    init {
        getAllClients()
    }

    fun getAllClients() {
//        return applicationRepository.getClients()
        clients.postValue(applicationRepository.getClients())

    }
}