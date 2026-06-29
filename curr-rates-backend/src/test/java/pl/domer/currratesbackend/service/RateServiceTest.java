package pl.domer.currratesbackend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;
import pl.domer.currratesbackend.dto.NbpResponseDto;
import pl.domer.currratesbackend.repository.CachedRangeRepository;
import pl.domer.currratesbackend.repository.RateRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RateServiceTest {

    @Mock
    private RateRepository rateRepository;

    @Mock
    private CachedRangeRepository cachedRangeRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private RateService rateService;

    @Test
    void shouldFetchFromApiWhenNotCached() {
        // given
        String currency = "USD";
        LocalDate date = LocalDate.of(2024, 6, 6);
        
        when(cachedRangeRepository.findFirstByCurrencyCodeAndRangeCovering(anyString(), any(), any()))
                .thenReturn(Optional.empty());

        NbpResponseDto response = NbpResponseDto.builder()
                .code("USD")
                .currency("Dolar")
                .table("A")
                .rates(new ArrayList<>(Collections.singletonList(
                        NbpResponseDto.RateDto.builder()
                                .no("1/A/2024")
                                .effectiveDate("2024-06-06")
                                .mid(4.0)
                                .build()
                )))
                .build();

        when(restTemplate.getForObject(anyString(), eq(NbpResponseDto.class)))
                .thenReturn(response);

        // when
        NbpResponseDto result = rateService.getRates(currency, date, date);

        // then
        assertThat(result).isNotNull();
        assertThat(result.getCode()).isEqualTo("USD");
        verify(restTemplate, times(1)).getForObject(anyString(), eq(NbpResponseDto.class));
        verify(rateRepository, atLeastOnce()).save(any());
        verify(cachedRangeRepository, times(1)).save(any());
    }
}
