package pl.domer.currratesbackend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.domer.currratesbackend.dto.NbpResponseDto;
import pl.domer.currratesbackend.service.RateService;

import java.time.LocalDate;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RateController.class)
class RateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RateService rateService;

    @Test
    void shouldReturnRates() throws Exception {
        // given
        NbpResponseDto response = NbpResponseDto.builder()
                .code("USD")
                .currency("Dolar amerykański")
                .table("A")
                .rates(Collections.singletonList(
                        NbpResponseDto.RateDto.builder()
                                .no("123/A/NBP/2024")
                                .effectiveDate("2024-06-06")
                                .mid(4.0)
                                .build()
                ))
                .build();

        when(rateService.getRates(eq("USD"), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(response);

        // when & then
        mockMvc.perform(get("/api/rates")
                        .param("currency", "USD")
                        .param("startDate", "2024-06-01")
                        .param("endDate", "2024-06-06"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("USD"))
                .andExpect(jsonPath("$.rates[0].mid").value(4.0));
    }
}
