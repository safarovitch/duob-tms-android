package tj.abad.duobtms.ui.outcome

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.remote.model.Application
import tj.abad.duobtms.data.repository.ApplicationRepository
import javax.inject.Inject

@HiltViewModel
class ApplicationViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository
) : ViewModel() {
    val applicationList = MutableLiveData<List<Application>>(listOf())
    val isRefreshing = MutableLiveData(false)

    fun getAllApplications() {
        applicationList.postValue(applicationRepository.getApplications())
        isRefreshing.postValue(false)
    }

    fun updateApplications() {
        applicationRepository.getNewApplications()
        getAllApplications()
    }
}