package br.com.planoconcursos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.planoconcursos.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.get(app).sessions()
    val sessions = dao.all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun save(session: Session, done: (Long) -> Unit) {
        viewModelScope.launch { done(dao.insert(session)) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { dao.delete(id) }
    }
}
