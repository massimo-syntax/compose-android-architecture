package com.example.myfeature

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Item
import com.example.domain.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

data class MyFeatureUiState(
    val isLoading: Boolean = false,
    val items: List<Item> = emptyList()
)

@HiltViewModel
class MyFeatureViewModel @Inject constructor(
    private val repository: ItemRepository
) : ViewModel() {

    val uiState: StateFlow<MyFeatureUiState> = repository.getItems()
        .map { items -> MyFeatureUiState(isLoading = false, items = items) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MyFeatureUiState(isLoading = true, items = emptyList())
        )

    fun insertItem() {
        viewModelScope.launch {
            val randomId = Random.nextInt(1, 1000)
            repository.insertItem(Item(id = "0", name = "Item #$randomId"))
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            repository.deleteItem(item)
        }
    }
}
