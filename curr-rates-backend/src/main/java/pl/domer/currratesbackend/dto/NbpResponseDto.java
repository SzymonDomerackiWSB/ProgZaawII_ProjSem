package pl.domer.currratesbackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class NbpResponseDto {
    private String table;
    private String currency;
    private String code;
    private List<RateDto> rates;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class RateDto {
        private String no;
        private String effectiveDate;
        private Double mid; // For table A
        private Double bid; // For table C (just in case)
        private Double ask; // For table C (just in case)
    }
}
