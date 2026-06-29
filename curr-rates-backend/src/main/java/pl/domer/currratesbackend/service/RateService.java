package pl.domer.currratesbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import pl.domer.currratesbackend.dto.NbpResponseDto;
import pl.domer.currratesbackend.exception.NbpNotFoundException;
import pl.domer.currratesbackend.model.CachedRangeEntity;
import pl.domer.currratesbackend.model.RateEntity;
import pl.domer.currratesbackend.repository.CachedRangeRepository;
import pl.domer.currratesbackend.repository.RateRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RateService {

    private final RateRepository rateRepository;
    private final CachedRangeRepository cachedRangeRepository;
    private final RestTemplate restTemplate;

    public NbpResponseDto getRates(String currency, LocalDate startDate, LocalDate endDate) {
        currency = currency.toUpperCase();
        
        Optional<CachedRangeEntity> cachedRange = cachedRangeRepository.findFirstByCurrencyCodeAndRangeCovering(currency, startDate, endDate);
        
        if (cachedRange.isPresent()) {
            List<RateEntity> rates = rateRepository.findAllByCurrencyCodeAndEffectiveDateBetweenOrderByEffectiveDateAsc(currency, startDate, endDate);
            if (!rates.isEmpty()) {
                return mapToDto(rates);
            }
        }

        NbpResponseDto response = fetchFromNbp(currency, startDate, endDate);
        saveToCache(response, startDate, endDate);
        return response;
    }

    private NbpResponseDto fetchFromNbp(String currency, LocalDate startDate, LocalDate endDate) {
        List<LocalDate[]> chunks = splitDateRange(startDate, endDate);
        NbpResponseDto finalResponse = null;

        for (LocalDate[] chunk : chunks) {
            NbpResponseDto partial = callNbpApi(currency, chunk[0], chunk[1]);
            if (finalResponse == null) {
                finalResponse = partial;
            } else {
                finalResponse.getRates().addAll(partial.getRates());
            }
        }
        return finalResponse;
    }

    private List<LocalDate[]> splitDateRange(LocalDate startDate, LocalDate endDate) {
        List<LocalDate[]> chunks = new ArrayList<>();
        LocalDate currentStart = startDate;
        while (currentStart.isBefore(endDate) || currentStart.isEqual(endDate)) {
            LocalDate currentEnd = currentStart.plusDays(366); // NBP limit is 367 days (including start and end)
            if (currentEnd.isAfter(endDate)) {
                currentEnd = endDate;
            }
            chunks.add(new LocalDate[]{currentStart, currentEnd});
            currentStart = currentEnd.plusDays(1);
        }
        return chunks;
    }

    private NbpResponseDto callNbpApi(String currency, LocalDate start, LocalDate end) {
        String url = String.format("https://api.nbp.pl/api/exchangerates/rates/a/%s/%s/%s/?format=json", currency, start, end);
        try {
            return restTemplate.getForObject(url, NbpResponseDto.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NbpNotFoundException(e.getResponseBodyAsString());
        }
    }

    private void saveToCache(NbpResponseDto response, LocalDate startDate, LocalDate endDate) {
        for (NbpResponseDto.RateDto r : response.getRates()) {
            RateEntity entity = RateEntity.builder()
                    .tableName(response.getTable())
                    .currencyName(response.getCurrency())
                    .currencyCode(response.getCode())
                    .no(r.getNo())
                    .effectiveDate(LocalDate.parse(r.getEffectiveDate()))
                    .mid(r.getMid())
                    .bid(r.getBid())
                    .ask(r.getAsk())
                    .build();
            try {
                rateRepository.save(entity);
            } catch (Exception e) {
                // Ignore duplicates or other save errors
            }
        }

        CachedRangeEntity cachedRange = CachedRangeEntity.builder()
                .currencyCode(response.getCode())
                .startDate(startDate)
                .endDate(endDate)
                .build();
        cachedRangeRepository.save(cachedRange);
    }

    private NbpResponseDto mapToDto(List<RateEntity> entities) {
        // Filter duplicates by effective date to ensure 1:1 response
        List<RateEntity> distinctEntities = entities.stream()
                .collect(Collectors.toMap(RateEntity::getEffectiveDate, e -> e, (e1, e2) -> e1))
                .values().stream()
                .sorted(Comparator.comparing(RateEntity::getEffectiveDate))
                .collect(Collectors.toList());

        RateEntity first = distinctEntities.get(0);
        return NbpResponseDto.builder()
                .table(first.getTableName())
                .currency(first.getCurrencyName())
                .code(first.getCurrencyCode())
                .rates(distinctEntities.stream().map(e -> NbpResponseDto.RateDto.builder()
                        .no(e.getNo())
                        .effectiveDate(e.getEffectiveDate().toString())
                        .mid(e.getMid())
                        .bid(e.getBid())
                        .ask(e.getAsk())
                        .build()).collect(Collectors.toList()))
                .build();
    }
}
