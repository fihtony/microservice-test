package ca.tarch.test.service.controller;

import ca.tarch.test.service.exception.GlobalExceptionHandler;
import ca.tarch.test.service.service.AppCheckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AppCheckController.class)
@Import({GlobalExceptionHandler.class, AppCheckService.class})
class AppCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void checkUpgrade_validOs_returns200AndResponse() throws Exception {
        mockMvc.perform(get("/check").param("os", "11"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.appUpgradeRequired").value(true));
    }

    @Test
    void checkUpgrade_os12_returnsFalse() throws Exception {
        mockMvc.perform(get("/check").param("os", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.appUpgradeRequired").value(false));
    }

    @Test
    void checkUpgrade_invalidOs_returns500WithErrorBody() throws Exception {
        mockMvc.perform(get("/check").param("os", "abc"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NumberFormatException"));
    }

    @Test
    void checkUpgrade_missingOs_returns500FromNPE() throws Exception {
        mockMvc.perform(get("/check"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("NullPointerException"));
    }
}
