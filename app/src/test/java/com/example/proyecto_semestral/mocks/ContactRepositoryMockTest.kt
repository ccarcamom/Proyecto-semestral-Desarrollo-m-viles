package com.example.proyecto_semestral.mocks

import com.example.proyecto_semestral.data.dto.contact.ContactResponseDto
import com.example.proyecto_semestral.data.dto.contact.CreateContactRequestDto
import com.example.proyecto_semestral.data.remote.ContactApi
import com.example.proyecto_semestral.data.repository.ContactRepositoryImpl
import com.example.proyecto_semestral.domain.repository.ContactDraft
import com.example.proyecto_semestral.domain.repository.ContactReceipt
import com.example.proyecto_semestral.domain.repository.ContactRepositoryException
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ContactRepositoryMockTest {
    private val api = mockk<ContactApi>()
    private val repository = ContactRepositoryImpl(api)
    private val draft = ContactDraft(7, " correo@test.cl ", " 123 ", " Pastelería ", " Local ", " Pequeño ", " Consulta ")

    // Verifica con MockK que Retrofit reciba los campos sin espacios y que la respuesta se mapee al recibo.
    @Test fun enviaDatosNormalizadosUnaSolaVez() = runTest {
        val expected = CreateContactRequestDto(7, "correo@test.cl", "123", "Pastelería", "Local", "Pequeño", "Consulta")
        coEvery { api.createContact(expected) } returns ContactResponseDto(10, "PENDIENTE")
        repository.send(draft) shouldBe ContactReceipt(10, "PENDIENTE")
        coVerify(exactly = 1) { api.createContact(expected) }
    }

    // Verifica que los campos opcionales en blanco se envíen como null y un estado nulo se convierta en texto vacío.
    @Test fun opcionalesVaciosSeEnvianComoNull() = runTest {
        val expected = CreateContactRequestDto(null, "correo@test.cl", null, "Pastelería", null, null, "Consulta")
        coEvery { api.createContact(expected) } returns ContactResponseDto(11, null)
        repository.send(draft.copy(userId = null, phone = " ", businessType = "", businessSize = " ")) shouldBe
            ContactReceipt(11, "")
        coVerify(exactly = 1) { api.createContact(expected) }
    }

    // Simula un HTTP 400 y verifica que se traduzca en una indicación para corregir el formulario.
    @Test fun error400SolicitaRevisarDatos() = runTest {
        val cause = HttpException(Response.error<Unit>(400, "{}".toResponseBody()))
        coEvery { api.createContact(any()) } throws cause
        val error = shouldThrow<ContactRepositoryException> { repository.send(draft) }
        error.message shouldBe "Revisa los datos del formulario."
        error.cause shouldBe cause
        coVerify(exactly = 1) { api.createContact(any()) }
    }

    // Simula un fallo HTTP del servidor y verifica el mensaje de envío fallido, preservando la causa.
    @Test fun error500SeTraduceAErrorDeEnvio() = runTest {
        val cause = HttpException(Response.error<Unit>(500, "{}".toResponseBody()))
        coEvery { api.createContact(any()) } throws cause
        val error = shouldThrow<ContactRepositoryException> { repository.send(draft) }
        error.message shouldBe "No se pudo enviar tu consulta."
        error.cause shouldBe cause
        coVerify(exactly = 1) { api.createContact(any()) }
    }

    // Simula una conexión caída sin usar Internet y verifica la excepción de dominio correspondiente.
    @Test fun falloDeRedSeTraduceAErrorDeConexion() = runTest {
        val cause = IOException("Sin red")
        coEvery { api.createContact(any()) } throws cause
        val error = shouldThrow<ContactRepositoryException> { repository.send(draft) }
        error.message shouldBe "No se pudo conectar con el servidor."
        error.cause shouldBe cause
        coVerify(exactly = 1) { api.createContact(any()) }
    }
}
