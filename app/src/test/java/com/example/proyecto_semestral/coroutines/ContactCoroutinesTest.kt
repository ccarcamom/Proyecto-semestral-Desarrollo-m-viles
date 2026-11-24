package com.example.proyecto_semestral.coroutines

import com.example.proyecto_semestral.domain.repository.ContactDraft
import com.example.proyecto_semestral.domain.repository.ContactReceipt
import com.example.proyecto_semestral.domain.repository.ContactRepository
import com.example.proyecto_semestral.domain.repository.ContactRepositoryException
import com.example.proyecto_semestral.testing.MainDispatcherRule
import com.example.proyecto_semestral.ui.viewmodel.contact.ContactUiState
import com.example.proyecto_semestral.ui.viewmodel.contact.ContactViewModel
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContactCoroutinesTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val draft = ContactDraft(1, "correo@test.cl", "", "Local", "", "", "Consulta")
    private val receipt = ContactReceipt(20, "PENDIENTE")

    private fun repository(action: suspend (ContactDraft) -> ContactReceipt) = object : ContactRepository {
        override suspend fun send(draft: ContactDraft) = action(draft)
    }

    // Verifica con tiempo virtual que el estado siga enviando antes de que termine la operación suspendida.
    @Test fun envioPermaneceActivoDuranteLaEspera() = runTest {
        val viewModel = ContactViewModel(repository { delay(1_000); receipt })
        viewModel.send(draft)
        runCurrent()
        viewModel.uiState.value shouldBe ContactUiState(isSending = true)
        advanceTimeBy(999)
        runCurrent()
        viewModel.uiState.value shouldBe ContactUiState(isSending = true)
        advanceUntilIdle()
        viewModel.uiState.value shouldBe ContactUiState(receipt = receipt)
    }

    // Verifica que StateFlow emita en orden los estados inicial, enviando y enviado al completar la corrutina.
    @Test fun flujoEmiteLaSecuenciaDeEnvio() = runTest {
        val states = mutableListOf<ContactUiState>()
        val viewModel = ContactViewModel(repository { delay(100); receipt })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { states.add(it) }
        }
        viewModel.send(draft)
        advanceUntilIdle()
        states shouldBe listOf(ContactUiState(), ContactUiState(isSending = true), ContactUiState(receipt = receipt))
    }

    // Verifica que un segundo intento durante un envío suspendido no invoque otra vez al repositorio.
    @Test fun envioEnCursoIgnoraOtroIntento() = runTest {
        var calls = 0
        val viewModel = ContactViewModel(repository { calls++; delay(1_000); receipt })
        viewModel.send(draft)
        runCurrent()
        viewModel.send(draft)
        runCurrent()
        calls shouldBe 1
        advanceUntilIdle()
        calls shouldBe 1
        viewModel.uiState.value shouldBe ContactUiState(receipt = receipt)
    }

    // Verifica que una excepción de dominio posterior a una suspensión termine la carga y publique su mensaje.
    @Test fun falloSuspendidoFinalizaElEnvio() = runTest {
        val viewModel = ContactViewModel(repository {
            delay(100)
            throw ContactRepositoryException("Servidor no disponible")
        })
        viewModel.send(draft)
        runCurrent()
        viewModel.uiState.value.isSending shouldBe true
        advanceUntilIdle()
        viewModel.uiState.value shouldBe ContactUiState(error = "Servidor no disponible")
    }

    // Verifica que un fallo inesperado asíncrono permita reintentar y obtener un recibo en el siguiente envío.
    @Test fun permiteReintentarTrasFalloInesperado() = runTest {
        var calls = 0
        val viewModel = ContactViewModel(repository {
            delay(100)
            calls++
            if (calls == 1) error("Fallo inesperado")
            receipt
        })
        viewModel.send(draft)
        advanceUntilIdle()
        viewModel.uiState.value shouldBe ContactUiState(error = "Ocurrió un error inesperado.")
        viewModel.send(draft)
        runCurrent()
        viewModel.uiState.value shouldBe ContactUiState(isSending = true)
        advanceUntilIdle()
        viewModel.uiState.value shouldBe ContactUiState(receipt = receipt)
        calls shouldBe 2
    }
}
