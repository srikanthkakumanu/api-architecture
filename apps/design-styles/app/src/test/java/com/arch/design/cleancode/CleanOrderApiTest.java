package com.arch.design.cleancode;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.arch.App;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** Outer ring: the whole stack end to end against H2. */
@SpringBootTest(classes = App.class)
class CleanOrderApiTest {

    private static final String VALID_ORDER = """
            {"customerId":"c-1","lines":[
              {"productId":"p-1","quantity":2,"unitPrice":10.00},
              {"productId":"p-2","quantity":1,"unitPrice":5.50}]}
            """;

    @Autowired
    WebApplicationContext context;

    MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String placeOrderAndGetId() throws Exception {
        String body = mvc.perform(post("/clean/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return body.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");
    }

    @Test
    void placeOrderPresentsFormattedTotal() throws Exception {
        mvc.perform(post("/clean/orders").contentType(MediaType.APPLICATION_JSON).content(VALID_ORDER))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.total").value("25.50 USD"));
    }

    @Test
    void emptyOrderIsRejectedByEntityRule() throws Exception {
        mvc.perform(post("/clean/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":\"c-1\",\"lines\":[]}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("Cannot place an empty order"));
    }

    @Test
    void viewOrder() throws Exception {
        String id = placeOrderAndGetId();

        mvc.perform(get("/clean/orders/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lines.length()").value(2));
    }

    @Test
    void viewUnknownOrderReturns404() throws Exception {
        mvc.perform(get("/clean/orders/00000000-0000-0000-0000-000000000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void cancelOrder() throws Exception {
        String id = placeOrderAndGetId();

        mvc.perform(post("/clean/orders/" + id + "/cancel"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void shipThenCancelIsRejected() throws Exception {
        String id = placeOrderAndGetId();

        mvc.perform(post("/clean/orders/" + id + "/ship"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHIPPED"));

        mvc.perform(post("/clean/orders/" + id + "/cancel"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.error").value("A shipped order cannot be cancelled"));
    }

    @Test
    void listOrders() throws Exception {
        placeOrderAndGetId();

        mvc.perform(get("/clean/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());
    }
}
