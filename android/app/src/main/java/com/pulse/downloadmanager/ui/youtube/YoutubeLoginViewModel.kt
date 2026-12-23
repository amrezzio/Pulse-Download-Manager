package com.pulse.downloadmanager.ui.youtube

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.downloadmanager.data.repository.YoutubeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

sealed interface YoutubeLoginEvent {
    data class CookiesExported(val count: Int) : YoutubeLoginEvent
    data class ExportFailed(val message: String) : YoutubeLoginEvent
}

@HiltViewModel
class YoutubeLoginViewModel @Inject constructor(
    private val youtubeRepository: YoutubeRepository
) : ViewModel() {

    private val _events = MutableSharedFlow<YoutubeLoginEvent>(
        extraBufferCapacity = 1
    )
    val events: SharedFlow<YoutubeLoginEvent> = _events.asSharedFlow()

    fun exportCookiesFromWebView() {
        viewModelScope.launch {
            try {
                val count = withContext(Dispatchers.IO) {
                    youtubeRepository.exportCookiesFromWebView()
                }

                _events.emit(YoutubeLoginEvent.CookiesExported(count))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _events.emit(
                    YoutubeLoginEvent.ExportFailed(
                        e.message ?: "Cookie export failed"
                    )
                )
            }
        }
    }
}