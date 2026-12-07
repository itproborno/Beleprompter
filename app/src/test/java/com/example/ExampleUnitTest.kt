package com.example

import com.example.data.local.ScriptDao
import com.example.data.local.ScriptEntity
import com.example.data.local.countWords
import com.example.data.local.estimateReadingMinutes
import com.example.data.repository.ScriptRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun wordCountAndEstimate_areAccurate() {
        assertEquals(0, countWords(""))
        assertEquals(0, countWords("   \n\t  "))
        assertEquals(5, countWords("Hello world from Beleprompter studio"))
        assertEquals(1, estimateReadingMinutes(5))
        assertEquals(2, estimateReadingMinutes(200))
    }

    @Test
    fun scriptRepository_savesLoadsAndDeletes() = runBlocking {
        val fakeDao = FakeScriptDao()
        val repository = ScriptRepository(fakeDao)

        val id = repository.saveScript(null, "  Opening Pitch  ", "Welcome to Beleprompter.")
        val list = repository.allScripts.first()
        assertEquals(1, list.size)
        assertEquals("Opening Pitch", list.first().title)

        val fetched = repository.getScriptById(id)
        assertEquals("Welcome to Beleprompter.", fetched?.content)

        val untitledId = repository.saveScript(null, "   ", "Body text")
        assertEquals("Untitled Script", repository.getScriptById(untitledId)?.title)

        repository.deleteScript(id)
        assertNull(repository.getScriptById(id))
        assertEquals(1, repository.allScripts.first().size)
    }

    private class FakeScriptDao : ScriptDao {
        private var nextId = 1L
        private val items = mutableListOf<ScriptEntity>()
        private val flow = MutableStateFlow<List<ScriptEntity>>(emptyList())

        override fun getAllScripts(): Flow<List<ScriptEntity>> = flow

        override suspend fun getScriptById(id: Long): ScriptEntity? =
            items.firstOrNull { it.id == id }

        override suspend fun upsertScript(script: ScriptEntity): Long {
            val assignedId = if (script.id == 0L) nextId++ else script.id
            val updated = script.copy(id = assignedId)
            items.removeAll { it.id == assignedId }
            items.add(0, updated)
            flow.value = items.toList()
            return assignedId
        }

        override suspend fun deleteScriptById(id: Long) {
            items.removeAll { it.id == id }
            flow.value = items.toList()
        }
    }
}
