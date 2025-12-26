package com.example.eclipsestoreworkshop.interfaces;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.eclipsestoreworkshop.application.RecipeService;
import com.example.eclipsestoreworkshop.domain.NotFoundException;
import com.example.eclipsestoreworkshop.domain.Recipe;

/**
 * Slice tests for RecipeController using @WebMvcTest.
 * Tests the web layer in isolation with mocked service layer.
 */
@WebMvcTest(RecipeController.class)
class RecipeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RecipeService recipeService;

    @Test
    void createRecipe_withValidRecipe_shouldReturnCreatedRecipe() throws Exception {
        // Given
        Recipe createdRecipe = new Recipe("Chocolate Cake", "Delicious chocolate cake");
        when(recipeService.createRecipe(any(), any(), anyInt(), anyInt(), anyInt(), any(), any(), any()))
                .thenReturn(createdRecipe);

        String recipeJson = """
                {
                    "title": "Chocolate Cake",
                    "description": "Delicious chocolate cake"
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipeJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Chocolate Cake")))
                .andExpect(jsonPath("$.description", is("Delicious chocolate cake")))
                .andExpect(jsonPath("$.id").exists());

        verify(recipeService).createRecipe("Chocolate Cake", "Delicious chocolate cake",
                0, 0, 0, null, null, null);
    }

    @Test
    void createRecipe_withoutTitle_shouldReturnBadRequest() throws Exception {
        // Given
        String recipeJson = """
                {
                    "description": "Delicious chocolate cake"
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipeJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllRecipes_shouldReturnListOfRecipes() throws Exception {
        // Given
        Recipe recipe1 = new Recipe("Pasta", "Italian pasta");
        Recipe recipe2 = new Recipe("Salad", "Fresh salad");
        List<Recipe> recipes = List.of(recipe1, recipe2);

        when(recipeService.getAllRecipes()).thenReturn(recipes);

        // When & Then
        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Pasta")))
                .andExpect(jsonPath("$[1].title", is("Salad")));

        verify(recipeService).getAllRecipes();
    }

    @Test
    void getAllRecipes_whenEmpty_shouldReturnEmptyList() throws Exception {
        // Given
        when(recipeService.getAllRecipes()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(recipeService).getAllRecipes();
    }

    @Test
    void getRecipeById_withExistingId_shouldReturnRecipe() throws Exception {
        // Given
        UUID recipeId = UUID.randomUUID();
        Recipe recipe = new Recipe("Pizza", "Homemade pizza");

        when(recipeService.getRecipe(recipeId)).thenReturn(recipe);

        // When & Then
        mockMvc.perform(get("/api/recipes/{id}", recipeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Pizza")))
                .andExpect(jsonPath("$.description", is("Homemade pizza")));

        verify(recipeService).getRecipe(recipeId);
    }

    @Test
    void getRecipeById_withNonExistentId_shouldReturnNotFound() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        when(recipeService.getRecipe(nonExistentId))
                .thenThrow(new NotFoundException("Recipe not found with id: " + nonExistentId));

        // When & Then
        mockMvc.perform(get("/api/recipes/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("Recipe not found")));

        verify(recipeService).getRecipe(nonExistentId);
    }

    @Test
    void searchRecipes_withMatchingTerm_shouldReturnMatchingRecipes() throws Exception {
        // Given
        Recipe recipe1 = new Recipe("Chocolate Cake", "Sweet");
        Recipe recipe2 = new Recipe("Chocolate Cookies", "Yummy");
        List<Recipe> recipes = List.of(recipe1, recipe2);

        when(recipeService.searchRecipes("chocolate")).thenReturn(recipes);

        // When & Then
        mockMvc.perform(get("/api/recipes/search")
                        .param("q", "chocolate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title", is("Chocolate Cake")))
                .andExpect(jsonPath("$[1].title", is("Chocolate Cookies")));

        verify(recipeService).searchRecipes("chocolate");
    }

    @Test
    void searchRecipes_withNoMatches_shouldReturnEmptyList() throws Exception {
        // Given
        when(recipeService.searchRecipes("nonexistent")).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/recipes/search")
                        .param("q", "nonexistent"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        verify(recipeService).searchRecipes("nonexistent");
    }

    @Test
    void updateRecipe_withValidData_shouldReturnUpdatedRecipe() throws Exception {
        // Given
        UUID recipeId = UUID.randomUUID();
        Recipe updatedRecipe = new Recipe("Updated Title", "Updated description");
        when(recipeService.updateRecipe(eq(recipeId), any(), any(), anyInt(), anyInt(), anyInt(),
                any(), any(), any()))
                .thenReturn(updatedRecipe);
        String updateJson = """
                {
                    "title": "Updated Title",
                    "description": "Updated description"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/recipes/{id}", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Updated Title")))
                .andExpect(jsonPath("$.description", is("Updated description")));

        verify(recipeService).updateRecipe(recipeId, "Updated Title", "Updated description",
                0, 0, 0, null, null, null);
    }

    @Test
    void updateRecipe_withoutTitle_shouldReturnBadRequest() throws Exception {
        // Given
        UUID recipeId = UUID.randomUUID();

        String updateJson = """
                {
                    "description": "Updated description"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/recipes/{id}", recipeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateRecipe_withNonExistentId_shouldReturnNotFound() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();

        when(recipeService.updateRecipe(eq(nonExistentId), any(), any(), anyInt(), anyInt(), anyInt(),
                any(), any(), any()))
                .thenThrow(new NotFoundException("Recipe not found with id: " + nonExistentId));

        String updateJson = """
                {
                    "title": "Updated Title",
                    "description": "Updated description"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/recipes/{id}", nonExistentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        verify(recipeService).updateRecipe(nonExistentId, "Updated Title", "Updated description",
                0, 0, 0, null, null, null);
    }

    @Test
    void deleteRecipe_withExistingId_shouldReturnNoContent() throws Exception {
        // Given
        UUID recipeId = UUID.randomUUID();
        doNothing().when(recipeService).deleteRecipe(recipeId);

        // When & Then
        mockMvc.perform(delete("/api/recipes/{id}", recipeId))
                .andExpect(status().isNoContent());

        verify(recipeService).deleteRecipe(recipeId);
    }

    @Test
    void deleteRecipe_withNonExistentId_shouldReturnNotFound() throws Exception {
        // Given
        UUID nonExistentId = UUID.randomUUID();
        doThrow(new NotFoundException("Recipe not found with id: " + nonExistentId))
                .when(recipeService).deleteRecipe(nonExistentId);

        // When & Then
        mockMvc.perform(delete("/api/recipes/{id}", nonExistentId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));

        verify(recipeService).deleteRecipe(nonExistentId);
    }

    @Test
    void countRecipes_shouldReturnCount() throws Exception {
        // Given
        when(recipeService.countRecipes()).thenReturn(5L);

        // When & Then
        mockMvc.perform(get("/api/recipes/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(5)));

        verify(recipeService).countRecipes();
    }

    @Test
    void countRecipes_whenEmpty_shouldReturnZero() throws Exception {
        // Given
        when(recipeService.countRecipes()).thenReturn(0L);

        // When & Then
        mockMvc.perform(get("/api/recipes/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", is(0)));

        verify(recipeService).countRecipes();
    }
}
