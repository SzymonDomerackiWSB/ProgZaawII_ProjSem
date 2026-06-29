package pl.domer.currratesbackend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.domer.currratesbackend.model.CachedRangeEntity;

import java.time.LocalDate;
import java.util.Optional;

public interface CachedRangeRepository extends JpaRepository<CachedRangeEntity, Long> {
    @Query("SELECT c FROM CachedRangeEntity c WHERE c.currencyCode = :currencyCode " +
           "AND c.startDate <= :startDate AND c.endDate >= :endDate")
    Optional<CachedRangeEntity> findFirstByCurrencyCodeAndRangeCovering(
            @Param("currencyCode") String currencyCode,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
