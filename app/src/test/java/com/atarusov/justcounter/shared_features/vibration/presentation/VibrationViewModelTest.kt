package com.atarusov.justcounter.shared_features.vibration.presentation

import androidx.lifecycle.ViewModelStore
import com.atarusov.justcounter.shared_features.vibration.data.VibrationRepository
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VibrationViewModelTest {
    private val store = ViewModelStore()
    private val repository = FakeRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        store.clear()
        Dispatchers.resetMain()
    }

    private fun viewModel(key: String = "vibration") = VibrationViewModel(repository).also {
        store.put(key, it)
    }

    @Test
    fun `toggle is ignored until initial setting is loaded`() = runTest {
        val viewModel = viewModel()
        viewModel.toggle()
        assertNull(viewModel.enabled.value)
        runCurrent()
        assertEquals(true, viewModel.enabled.value)
        assertEquals(emptyList<Boolean>(), repository.writes)
    }

    @Test
    fun `read failure disables vibration and reports error without preventing saves`() = runTest {
        repository.failRead = true
        val viewModel = viewModel()
        runCurrent()
        assertEquals(false, viewModel.enabled.value)
        assertEquals(VibrationError.Read, viewModel.errors.first())

        viewModel.toggle()
        runCurrent()
        assertEquals(true, repository.saved)
    }

    @Test
    fun `write failure reports error and next toggle can still be saved`() = runTest {
        val viewModel = viewModel()
        runCurrent()
        repository.failWrite = true
        viewModel.toggle()
        assertEquals(false, viewModel.enabled.value)
        runCurrent()
        assertEquals(VibrationError.Write, viewModel.errors.first())
        assertEquals(false, viewModel.enabled.value)

        repository.failWrite = false
        viewModel.toggle()
        runCurrent()
        assertEquals(true, repository.saved)
        assertEquals(listOf(false, true), repository.writes)
    }

    @Test
    fun `rapid toggles update immediately and last choice wins during slow save`() = runTest {
        val viewModel = viewModel()
        runCurrent()
        val gate = CompletableDeferred<Unit>()
        repository.saveGate = gate
        viewModel.toggle()
        runCurrent()

        viewModel.toggle()
        viewModel.toggle()
        viewModel.toggle()
        assertEquals(true, viewModel.enabled.value)
        assertEquals(listOf(false), repository.writes)

        gate.complete(Unit)
        runCurrent()
        assertEquals(listOf(false, true), repository.writes)
        assertEquals(true, repository.saved)
    }

    @Test
    fun `saved choice is restored by a new view model`() = runTest {
        val first = viewModel("first")
        runCurrent()
        first.toggle()
        runCurrent()

        val restored = viewModel("restored")
        runCurrent()
        assertEquals(false, restored.enabled.value)
    }

    private class FakeRepository : VibrationRepository {
        var saved = true
        var failRead = false
        var failWrite = false
        var saveGate: CompletableDeferred<Unit>? = null
        val writes = mutableListOf<Boolean>()

        override suspend fun readEnabled(): Boolean {
            if (failRead) throw IOException("Read failed")
            return saved
        }

        override suspend fun setEnabled(enabled: Boolean) {
            writes += enabled
            saveGate?.await()
            if (failWrite) throw IOException("Write failed")
            saved = enabled
        }
    }
}
