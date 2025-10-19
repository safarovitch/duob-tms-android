package tj.abad.duobtms.ui.outcome

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.local.store.DataStoreManager
import tj.abad.duobtms.data.local.store.DataStoreManager.Companion.IS_LOADING
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ApplicationViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository,
    val dataStoreManager: DataStoreManager
) : ViewModel() {
    val applicationList = MutableLiveData<List<Application>>(listOf())

    fun getAllApplications() = viewModelScope.launch {
        applicationList.postValue(applicationRepository.getApplications())
        dataStoreManager.storeValue(IS_LOADING, false)
    }

    fun updateApplications() = viewModelScope.launch {
        applicationRepository.getNewApplications()
        getAllApplications()
    }
}