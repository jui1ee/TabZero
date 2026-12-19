package com.tabzero.item;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.tabzero.support.AbstractPostgresIT;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@AutoConfigureMockMvc
class AuthItemFlowIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mockMvc;

    private String register(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"displayName\":\"Test\","
                                + "\"password\":\"password123\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    @Test
    void registerSaveAndListFlow() throws Exception {
        String token = register("flow-" + UUID.randomUUID() + "@example.com");

        MvcResult saved = mockMvc.perform(post("/api/v1/items")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com/article\",\"note\":\"hi\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.duplicate", is(false)))
                .andReturn();
        String itemId = JsonPath.read(saved.getResponse().getContentAsString(), "$.item.id");

        mockMvc.perform(get("/api/v1/items").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements", is(1)));

        mockMvc.perform(get("/api/v1/items/" + itemId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalUrl", is("https://example.com/article")));
    }

    @Test
    void duplicateSaveReturnsExistingItem() throws Exception {
        String token = register("dup-" + UUID.randomUUID() + "@example.com");
        String body = "{\"url\":\"https://example.com/dup\"}";

        mockMvc.perform(post("/api/v1/items").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/items").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duplicate", is(true)));
    }

    @Test
    void usersCannotSeeEachOthersItems() throws Exception {
        String tokenA = register("a-" + UUID.randomUUID() + "@example.com");
        String tokenB = register("b-" + UUID.randomUUID() + "@example.com");

        MvcResult saved = mockMvc.perform(post("/api/v1/items")
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"https://example.com/private-a\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String itemId = JsonPath.read(saved.getResponse().getContentAsString(), "$.item.id");

        mockMvc.perform(get("/api/v1/items/" + itemId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(tokenB)))
                .andExpect(status().isNotFound());
    }

    @Test
    void unauthenticatedRequestsAreRejected() throws Exception {
        mockMvc.perform(get("/api/v1/items"))
                .andExpect(status().isUnauthorized());
    }
}
