package com.example.demo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Integration tests for {@link MessageController} endpoint behavior.
 */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "demo.message=Hello from test case")
class MessageControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /message returns configured demo.message")
    void messageEndpointReturnsConfiguredProperty() throws Exception {
        mockMvc.perform(get("/message"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello from test case"));
    }
}
