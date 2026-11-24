package com.example.proyecto_semestral.business

import com.example.proyecto_semestral.domain.repository.RecipeRepository
import com.example.proyecto_semestral.domain.repository.RecipeRepositoryException
import com.example.proyecto_semestral.model.recipe.RecipePage
import com.example.proyecto_semestral.model.recipe.RecipeSummary
import com.example.proyecto_semestral.testing.MainDispatcherRule
import com.example.proyecto_semestral.ui.viewmodel.recipe.RecipeListUiState
import com.example.proyecto_semestral.ui.viewmodel.recipe.RecipeListViewModel
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeListBusinessTest {
    @get:Rule val mainDispatcherRule = MainDispatcherRule()
    private val repository = mockk<RecipeRepository>()
    private val firstRecipe = RecipeSummary(1, "Torta", "Chocolate", null, "30 min", null)
    private val firstPage = RecipePage(listOf(firstRecipe), 0, 1, 2, 2, true, false)

    // Verifica que un catálogo sin recetas muestre el estado vacío y no un éxito sin contenido.
    @Test fun catalogoVacioMuestraEmpty() = runTest {
        coEvery { repository.getRecipes(null, null, 0) } returns firstPage.copy(recipes = emptyList())
        val viewModel = RecipeListViewModel(repository)
        viewModel.loadRecipes()
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Empty
    }

    // Verifica que una página con resultados conserve las recetas y habilite la paginación.
    @Test fun resultadosHabilitanMasPaginas() = runTest {
        coEvery { repository.getRecipes(null, null, 0) } returns firstPage
        val viewModel = RecipeListViewModel(repository)
        viewModel.loadRecipes()
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Success(firstPage, hasMore = true)
    }

    // Verifica que el mensaje de un error de dominio llegue al estado visible para el usuario.
    @Test fun errorDelRepositorioSeMuestra() = runTest {
        coEvery { repository.getRecipes(null, null, 0) } throws RecipeRepositoryException("Sin conexión")
        val viewModel = RecipeListViewModel(repository)
        viewModel.loadRecipes()
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Error("Sin conexión")
    }

    // Verifica que cargar más acumule las recetas y deshabilite la paginación al llegar al final.
    @Test fun siguientePaginaAcumulaResultados() = runTest {
        val secondRecipe = firstRecipe.copy(id = 2, title = "Galletas")
        val lastPage = firstPage.copy(recipes = listOf(secondRecipe), page = 1, isFirst = false, isLast = true)
        coEvery { repository.getRecipes("dulce", 3L, 0) } returns firstPage
        coEvery { repository.getRecipes("dulce", 3L, 1) } returns lastPage
        val viewModel = RecipeListViewModel(repository)
        viewModel.loadRecipes("dulce", 3L)
        advanceUntilIdle()
        viewModel.loadMore()
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Success(
            lastPage.copy(recipes = listOf(firstRecipe, secondRecipe)), hasMore = false
        )
        viewModel.loadMore()
        advanceUntilIdle()
        coVerify(exactly = 2) { repository.getRecipes(any(), any(), any()) }
    }

    // Verifica que reintentar después de un fallo reutilice la búsqueda y categoría seleccionadas.
    @Test fun reintentarConservaFiltros() = runTest {
        coEvery { repository.getRecipes("torta", 4L, 0) } throws RecipeRepositoryException("Temporal")
        val viewModel = RecipeListViewModel(repository)
        viewModel.loadRecipes("torta", 4L)
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Error("Temporal")
        coEvery { repository.getRecipes("torta", 4L, 0) } returns firstPage
        viewModel.retry()
        advanceUntilIdle()
        viewModel.uiState.value shouldBe RecipeListUiState.Success(firstPage, hasMore = true)
        coVerify(exactly = 2) { repository.getRecipes("torta", 4L, 0) }
    }
}
