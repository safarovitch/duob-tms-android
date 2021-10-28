package tj.abad.duobtms.ui.road

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.data.repository.RoadRepository
import javax.inject.Inject

@HiltViewModel
class RoadListViewModel @Inject constructor(
    private val roadRepository: RoadRepository
) : ViewModel() {

    val roadList = MutableLiveData<List<Road>>(listOf())
    val isRefreshing = MutableLiveData(false)

    fun getAllRoads() {
        roadList.postValue(roadRepository.getRoads())
        isRefreshing.value = false
    }

    fun updateRoads() {
        roadRepository.getNewRoads()
        getAllRoads()
    }
}