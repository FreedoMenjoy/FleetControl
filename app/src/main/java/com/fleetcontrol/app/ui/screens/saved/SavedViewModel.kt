package com.fleetcontrol.app.ui.screens.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fleetcontrol.app.R
import com.fleetcontrol.app.data.export.OrderJson
import com.fleetcontrol.app.domain.model.OrderValidationException
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.repository.SavedOrderRepository
import com.fleetcontrol.app.domain.usecase.order.RenameOrderUseCase
import com.fleetcontrol.app.ui.common.Notice
import com.fleetcontrol.app.ui.common.uiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedViewModel(private val repository: SavedOrderRepository) : ViewModel() {

    private val renameOrder = RenameOrderUseCase(repository)

    val orders: StateFlow<List<SavedOrder>> = repository.orders
        .map { list -> list.sortedByDescending { it.createdAt } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, repository.orders.value.sortedByDescending { it.createdAt })

    private val _notice = MutableStateFlow<Notice?>(null)
    val notice: StateFlow<Notice?> = _notice.asStateFlow()

    fun delete(id: String) {
        viewModelScope.launch { repository.delete(id) }
    }

    fun rename(id: String, name: String) {
        viewModelScope.launch {
            if (renameOrder(id, name)) _notice.value = Notice(uiText(R.string.fc_msg_renamed))
        }
    }

    fun importText(text: String?) {
        if (text == null) {
            _notice.value = Notice(uiText(R.string.fc_import_fail), isError = true)
            return
        }
        OrderJson.decode(text)
            .onSuccess { order ->
                viewModelScope.launch {
                    repository.save(order)
                    _notice.value = Notice(uiText(R.string.fc_import_ok, order.name))
                }
            }
            .onFailure { error ->
                val message = if (error is OrderValidationException) R.string.fc_import_invalid_values else R.string.fc_import_bad_file
                _notice.value = Notice(uiText(message), isError = true)
            }
    }

    fun showNotice(notice: Notice) {
        _notice.value = notice
    }

    fun clearNotice() {
        _notice.value = null
    }
}
