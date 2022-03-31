package tj.abad.duobtms.ui.road

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import tj.abad.duobtms.data.remote.model.Road
import tj.abad.duobtms.data.repository.RoadRepository
import javax.inject.Inject

@HiltViewModel
class RoadListViewModel @Inject constructor(
    private val roadRepository: RoadRepository
) : ViewModel() {

    val roadList = MutableLiveData<List<Road>>(listOf())

    fun getAllRoads(isIncome: Boolean) = viewModelScope.launch{
        roadList.postValue(roadRepository.getRoads(isIncome))
    }
}