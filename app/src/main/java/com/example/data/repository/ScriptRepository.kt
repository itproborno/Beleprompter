package com.example.data.repository

import com.example.data.local.ScriptDao
import com.example.data.local.ScriptEntity
import kotlinx.coroutines.flow.Flow

class ScriptRepository(private val scriptDao: ScriptDao) {
    val allScripts: Flow<List<ScriptEntity>> = scriptDao.getAllScripts()

    suspend fun getScriptById(id: Long): ScriptEntity? = scriptDao.getScriptById(id)

    suspend fun saveScript(id: Long?, title: String, content: String): Long {
        val cleanTitle = title.trim().ifEmpty { "Untitled Script" }
        val script = ScriptEntity(
            id = id ?: 0L,
            title = cleanTitle,
            content = content,
            updatedAt = System.currentTimeMillis()
        )
        return scriptDao.upsertScript(script)
    }

    suspend fun deleteScript(id: Long) {
        scriptDao.deleteScriptById(id)
    }
}
