package com.jfcbxp.supervendedor.dto.response;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class MetaResponseTest {

    @Test
    void returnsZeroForMissingOrInvalidPeriod() {
        MetaResponse withoutDates = new MetaResponse();
        MetaResponse invalidPeriod = MetaResponse.builder()
                .dataInicial(LocalDate.now())
                .dataFinal(LocalDate.now().minusDays(1))
                .build();

        assertThat(withoutDates.getProgressoPeriodo()).isZero();
        assertThat(invalidPeriod.getProgressoPeriodo()).isZero();
    }

    @Test
    void handlesSingleDayPeriodAndClampsProgress() {
        LocalDate today = LocalDate.now();
        MetaResponse currentSingleDay = MetaResponse.builder()
                .dataInicial(today)
                .dataFinal(today)
                .build();
        MetaResponse futureSingleDay = MetaResponse.builder()
                .dataInicial(today.plusDays(1))
                .dataFinal(today.plusDays(1))
                .build();
        MetaResponse completedPeriod = MetaResponse.builder()
                .dataInicial(today.minusDays(10))
                .dataFinal(today.minusDays(1))
                .build();

        assertThat(currentSingleDay.getProgressoPeriodo()).isEqualTo(100);
        assertThat(futureSingleDay.getProgressoPeriodo()).isZero();
        assertThat(completedPeriod.getProgressoPeriodo()).isEqualTo(100);
    }
}
