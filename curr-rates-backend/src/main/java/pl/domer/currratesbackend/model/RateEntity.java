package pl.domer.currratesbackend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "table_name")
    private String tableName;
    
    @Column(name = "currency_name")
    private String currencyName;
    
    @Column(name = "currency_code")
    private String currencyCode;
    
    @Column(name = "no")
    private String no;
    
    @Column(name = "effective_date")
    private LocalDate effectiveDate;
    
    private Double mid;
    private Double bid;
    private Double ask;
}
