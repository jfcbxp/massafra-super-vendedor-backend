package com.jfcbxp.supervendedor.dto;

import com.jfcbxp.supervendedor.dto.request.AgendamentoRequest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class JsonDateFormatTest {

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void preservesAppointmentDateFormatWhenSerializingAndDeserializing() {
        AgendamentoRequest request = AgendamentoRequest.builder()
                .dataAgendamento(LocalDate.of(2026, 12, 2))
                .build();

        String json = mapper.writeValueAsString(request);

        assertThat(json).contains("\"dataAgendamento\":\"02/12/2026\"");
        assertThat(mapper.readValue(json, AgendamentoRequest.class).getDataAgendamento())
                .isEqualTo(LocalDate.of(2026, 12, 2));
    }
}
