package com.maybank.favorites.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

// Integration tests for the FavoriteController. Uses MockMvc to perform HTTP requests against the controller and verifies the responses
@SpringBootTest
@AutoConfigureMockMvc
class FavoriteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Test creating a new favorite and listing favorites with pagination
    @Test
    void createsAndListsFavorite() throws Exception {
        String body = """
                {"placeId":"test/1","name":"Test Place","address":"Kuala Lumpur","lat":3.1,"lng":101.7}
                """;

        mockMvc.perform(post("/api/favorites").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Test Place"))
                // provider defaults to osm when the client doesn't send one
                .andExpect(jsonPath("$.source").value("osm"));

        mockMvc.perform(get("/api/favorites").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.content").isArray());
    }

    // Test that the provider source is persisted correctly
    @Test
    void persistsTheProviderSource() throws Exception {
        String body = """
                {"placeId":"google/abc","name":"Google Place","address":"Kuala Lumpur","lat":3.1,"lng":101.7,"source":"google"}
                """;

        mockMvc.perform(post("/api/favorites").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.source").value("google"));
    }

    // Test that the OSM boundary is persisted correctly
    @Test
    void persistsTheOsmBoundary() throws Exception {
        // boundary is stored verbatim as a JSON string and returned unchanged
        String body = """
                {"placeId":"osm:way:99","name":"Boundary Place","address":"KL","lat":3.1,"lng":101.7,"source":"osm",\
                "boundary":"{\\"type\\":\\"Polygon\\",\\"coordinates\\":[[[101.7,3.1],[101.8,3.1],[101.8,3.2],[101.7,3.1]]]}"}
                """;

        mockMvc.perform(post("/api/favorites").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.boundary").value(
                        "{\"type\":\"Polygon\",\"coordinates\":[[[101.7,3.1],[101.8,3.1],[101.8,3.2],[101.7,3.1]]]}"));
    }

    // Test that a favorite without a name is rejected
    @Test
    void rejectsFavoriteWithoutName() throws Exception {
        String body = """
                {"placeId":"test/2","lat":3.1,"lng":101.7}
                """;

        mockMvc.perform(post("/api/favorites").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("name must not be blank"));
    }
}
