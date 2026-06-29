package pl.domer.currratesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.domer.currratesbackend.model.RateEntity;

import java.time.LocalDate;
import java.util.List;

public interface RateRepository extends JpaRepository<RateEntity, Long> {
    List<RateEntity> findAllByCurrencyCodeAndEffectiveDateBetweenOrderByEffectiveDateAsc(
            String currencyCode, LocalDate startDate, LocalDate endDate);
}
