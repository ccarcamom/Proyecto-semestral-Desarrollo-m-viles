package com.example.proyecto_semestral.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.proyecto_semestral.ui.components.PrimaryButton
import com.example.proyecto_semestral.ui.components.SelectionField
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FormComponentsTest {
    @get:Rule val composeRule = createComposeRule()

    private val buttonTag = "contact_send_button"
    private val sizeTag = "business_size_selector"
    private val smallOptionTag = "${sizeTag}_option_0"
    private val largeOptionTag = "${sizeTag}_option_1"

    // Verifica que el botón principal muestre su etiqueta y esté habilitado de forma predeterminada.
    @Test fun botonMuestraEtiquetaYEstaHabilitado() {
        composeRule.setContent {
            MaterialTheme { PrimaryButton("Enviar", onClick = {}, modifier = Modifier.testTag(buttonTag)) }
        }
        composeRule.onNodeWithTag(buttonTag)
            .assertIsDisplayed().assertIsEnabled().assertTextEquals("Enviar")
    }

    // Verifica que pulsar un botón habilitado ejecute exactamente una vez la acción proporcionada.
    @Test fun botonEjecutaLaAccionAlPulsarlo() {
        var clicks = 0
        composeRule.setContent {
            MaterialTheme { PrimaryButton("Enviar", onClick = { clicks++ }, modifier = Modifier.testTag(buttonTag)) }
        }
        composeRule.onNodeWithTag(buttonTag).performClick()
        composeRule.runOnIdle { assertEquals(1, clicks) }
    }

    // Verifica que un botón deshabilitado no ejecute su acción cuando se intenta pulsarlo.
    @Test fun botonDeshabilitadoNoEjecutaLaAccion() {
        var clicks = 0
        composeRule.setContent {
            MaterialTheme {
                PrimaryButton("Enviar", onClick = { clicks++ }, enabled = false, modifier = Modifier.testTag(buttonTag))
            }
        }
        composeRule.onNodeWithTag(buttonTag).assertIsNotEnabled().performClick()
        composeRule.runOnIdle { assertEquals(0, clicks) }
    }

    // Verifica que el selector vacío muestre la ayuda y despliegue las opciones al pulsarlo.
    @Test fun selectorMuestraAyudaYAbreOpciones() {
        composeRule.setContent {
            MaterialTheme {
                SelectionField("", listOf("Pequeño", "Grande"), {}, placeholder = "Selecciona tamaño", testTag = sizeTag)
            }
        }
        composeRule.onNodeWithTag(sizeTag).assertIsDisplayed().assertTextEquals("Selecciona tamaño")
        composeRule.onNodeWithTag(smallOptionTag).assertDoesNotExist()
        composeRule.onNodeWithTag(sizeTag).performClick()
        composeRule.onNodeWithTag(smallOptionTag).assertIsDisplayed().assertTextEquals("Pequeño")
        composeRule.onNodeWithTag(largeOptionTag).assertIsDisplayed().assertTextEquals("Grande")
    }

    // Verifica que elegir una opción notifique el nuevo valor, actualice el campo y cierre el menú.
    @Test fun seleccionarOpcionActualizaValorYCierraMenu() {
        val selected = mutableStateOf("")
        var changes = 0
        composeRule.setContent {
            MaterialTheme {
                SelectionField(selected.value, listOf("Pequeño", "Grande"), {
                    selected.value = it
                    changes++
                }, placeholder = "Selecciona tamaño", testTag = sizeTag)
            }
        }
        composeRule.onNodeWithTag(sizeTag).performClick()
        composeRule.onNodeWithTag(smallOptionTag).performClick()
        composeRule.runOnIdle {
            assertEquals("Pequeño", selected.value)
            assertEquals(1, changes)
        }
        composeRule.onNodeWithTag(sizeTag).assertIsDisplayed().assertTextEquals("Pequeño")
        composeRule.onNodeWithTag(smallOptionTag).assertDoesNotExist()
        composeRule.onNodeWithTag(largeOptionTag).assertDoesNotExist()
    }
}
