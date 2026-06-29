package pl.domer.currratesbackend.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import pl.domer.currratesbackend.model.RateEntity;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RateRepositoryTest {

    @Autowired
    private RateRepository rateRepository;

    @Test
    void shouldSaveAndFindRate() {
        // given
        RateEntity rate = RateEntity.builder()
                .currencyCode("USD")
                .effectiveDate(LocalDate.now())
                .mid(4.0)
                .build();

        // when
        rateRepository.save(rate);

        // then
        List<RateEntity> found = rateRepository.findAllByCurrencyCodeAndEffectiveDateBetweenOrderByEffectiveDateAsc(
                "USD", LocalDate.now().minusDays(1), LocalDate.now().plusDays(1));
        
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getCurrencyCode()).isEqualTo("USD");
        assertThat(found.get(0).getMid()).isEqualTo(4.0);
    }
}
