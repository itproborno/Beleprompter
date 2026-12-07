package com.example.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.countWords
import com.example.data.repository.ScriptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorUiState(
    val scriptId: Long? = null,
    val title: String = "",
    val content: String = "",
    val wordCount: Int = 0,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)

class EditorViewModel(
    private val scriptIdArg: Long,
    private val scriptRepository: ScriptRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    init {
        if (scriptIdArg > 0L) {
            loadScript(scriptIdArg)
        }
    }

    private fun loadScript(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val loaded = scriptRepository.getScriptById(id)
            if (loaded != null) {
                _uiState.update {
                    it.copy(
                        scriptId = loaded.id,
                        title = loaded.title,
                        content = loaded.content,
                        wordCount = countWords(loaded.content),
                        isLoading = false
                    )
                }
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, isSaved = false) }
    }

    fun onContentChange(newContent: String) {
        _uiState.update {
            it.copy(
                content = newContent,
                wordCount = countWords(newContent),
                isSaved = false
            )
        }
    }

    fun saveScript(onSaved: (Long) -> Unit = {}) {
        val current = _uiState.value
        viewModelScope.launch {
            val savedId = scriptRepository.saveScript(
                id = current.scriptId,
                title = current.title,
                content = current.content
            )
            _uiState.update {
                it.copy(
                    scriptId = savedId,
                    title = current.title.trim().ifEmpty { "Untitled Script" },
                    isSaved = true
                )
            }
            onSaved(savedId)
        }
    }

    class Factory(
        private val scriptId: Long,
        private val scriptRepository: ScriptRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(scriptId, scriptRepository) as T
        }
    }
}
