package ca.tarch.test.service.controller;

import ca.tarch.test.service.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ToolsController.class)
@Import(GlobalExceptionHandler.class)
class ToolsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void calc_validInput_returnsResult() throws Exception {
        mockMvc.perform(get("/tools/calc").param("x", "5").param("y", "3").param("op", "add"))
                .andExpect(status().isOk())
                .andExpect(content().string("8"));
        mockMvc.perform(get("/tools/calc").param("x", "10").param("y", "2").param("op", "div"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));
    }

    @Test
    void calc_invalidNumber_returns500() throws Exception {
        mockMvc.perform(get("/tools/calc").param("x", "abc").param("y", "2").param("op", "add"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NumberFormatException"));
    }

    @Test
    void calc_missingOp_returns500() throws Exception {
        mockMvc.perform(get("/tools/calc").param("x", "1").param("y", "2"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NullPointerException"));
    }

    @Test
    void calc_divideByZero_returns500() throws Exception {
        mockMvc.perform(get("/tools/calc").param("x", "10").param("y", "0").param("op", "div"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("ArithmeticException"));
    }

    @Test
    void itemAt_validIndex_returnsItem() throws Exception {
        mockMvc.perform(get("/tools/item-at").param("index", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Banana"));
    }

    @Test
    void itemAt_invalidIndex_returns500() throws Exception {
        mockMvc.perform(get("/tools/item-at").param("index", "99"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("ArrayIndexOutOfBoundsException"));
    }

    @Test
    void itemAt_nonNumericIndex_returns500() throws Exception {
        mockMvc.perform(get("/tools/item-at").param("index", "foo"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NumberFormatException"));
    }

    @Test
    void normalize_validId_returnsNormalized() throws Exception {
        mockMvc.perform(get("/tools/normalize").param("id", "ABC"))
                .andExpect(status().isOk())
                .andExpect(content().string("abc"));
    }

    @Test
    void normalize_missingId_returns500() throws Exception {
        mockMvc.perform(get("/tools/normalize"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NullPointerException"));
    }
}
