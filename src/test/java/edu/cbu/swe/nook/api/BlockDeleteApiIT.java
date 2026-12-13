package edu.cbu.swe.nook.api;

import com.jayway.jsonpath.JsonPath;
import edu.cbu.swe.nook.support.ApiClient;
import edu.cbu.swe.nook.support.IntegrationTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** SR-27 (CR-07, NOOK-25): A maintenance block can be deleted while now <= start, but is rejected with 422 ALREADY_STARTED once started. */
class BlockDeleteApiIT extends IntegrationTestBase {

    ApiClient api;

    @BeforeEach
    void client() {
        api = new ApiClient(mvc);
    }

    @Test
    void baslamamisBlokSilinir() throws Exception {
        String created = api.postJson("desk", "/api/admin/blocks",
                        "{\"roomCode\":\"A-1\",\"start\":\"2026-12-15T10:00\",\"end\":\"2026-12-15T12:00\",\"reason\":\"BakÄ±m\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        api.delete("desk", "/api/admin/blocks/{id}", id)
                .andExpect(status().isNoContent());

        api.get("desk", "/api/admin/day?date=2026-12-15")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocks.length()").value(0));
    }

    @Test
    void baslamisBlokSilinemezVeYerindeKalir() throws Exception {
        String created = api.postJson("desk", "/api/admin/blocks",
                        "{\"roomCode\":\"A-1\",\"start\":\"2026-12-15T10:00\",\"end\":\"2026-12-15T12:00\",\"reason\":\"BakÄ±m\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        CLOCK.set(LocalDateTime.parse("2026-12-15T10:01"));

        api.delete("desk", "/api/admin/blocks/{id}", id)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("ALREADY_STARTED"));

        api.get("desk", "/api/admin/day?date=2026-12-15")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.blocks.length()").value(1));
    }

    @Test
    void tamBaslangicDakikasindaBlokSilinir() throws Exception {
        String created = api.postJson("desk", "/api/admin/blocks",
                        "{\"roomCode\":\"A-1\",\"start\":\"2026-12-15T10:00\",\"end\":\"2026-12-15T12:00\",\"reason\":\"BakÄ±m\"}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(created, "$.id");

        CLOCK.set(LocalDateTime.parse("2026-12-15T10:00"));

        api.delete("desk", "/api/admin/blocks/{id}", id)
                .andExpect(status().isNoContent());
    }
}