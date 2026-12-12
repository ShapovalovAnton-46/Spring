package com.example.apartmentrental;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class ApartmentRestControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void completeRestLifecycleAndFilteringAndBothPatchFormats() throws Exception {
        String created = mockMvc.perform(post("/api/v1/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"Integration test apartment",
                                  "address":"Київ, вул. Інтеграційна, 101",
                                  "description":"Початковий опис",
                                  "price":16000,
                                  "rooms":2,
                                  "area":50.5,
                                  "floor":5,
                                  "furnished":true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();

        long id = com.fasterxml.jackson.databind.json.JsonMapper.builder().build()
                .readTree(created).get("id").asLong();

        mockMvc.perform(get("/api/v1/apartments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Integration test apartment")));

        mockMvc.perform(get("/api/v1/apartments")
                        .param("location", "Інтеграційна")
                        .param("rooms", "2")
                        .param("page", "0")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()", is(1)))
                .andExpect(jsonPath("$.content[0].id", is((int) id)))
                .andExpect(jsonPath("$.size", is(1)));

        mockMvc.perform(put("/api/v1/apartments/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title":"After PUT",
                                  "address":"Київ, вул. PUT, 1",
                                  "description":"Повна заміна",
                                  "price":18000,
                                  "rooms":3,
                                  "area":70,
                                  "floor":7,
                                  "furnished":false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("After PUT")))
                .andExpect(jsonPath("$.rooms", is(3)));

        mockMvc.perform(patch("/api/v1/apartments/{id}", id)
                        .contentType("application/json-patch+json")
                        .content("""
                                [
                                  {"op":"replace","path":"/price","value":19500},
                                  {"op":"add","path":"/description","value":"Оновлено RFC 6902"}
                                ]
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price", is(19500)))
                .andExpect(jsonPath("$.description", containsString("RFC 6902")))
                .andExpect(jsonPath("$.title", is("After PUT")));

        mockMvc.perform(patch("/api/v1/apartments/{id}", id)
                        .contentType("application/merge-patch+json")
                        .content("""
                                {"title":"After Merge Patch","furnished":true,"description":null}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("After Merge Patch")))
                .andExpect(jsonPath("$.price", is(19500)))
                .andExpect(jsonPath("$.furnished", is(true)))
                .andExpect(jsonPath("$.description").value(org.hamcrest.Matchers.nullValue()));

        mockMvc.perform(delete("/api/v1/apartments/{id}", id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(emptyString()));

        mockMvc.perform(get("/api/v1/apartments/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void validationAndPaginationErrorsReturnBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/apartments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Bad","address":"Київ","price":-10,"rooms":0,"area":0,"floor":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));

        mockMvc.perform(get("/api/v1/apartments").param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)));
    }
}
