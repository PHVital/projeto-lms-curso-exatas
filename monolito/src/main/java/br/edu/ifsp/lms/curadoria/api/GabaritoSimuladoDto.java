package br.edu.ifsp.lms.curadoria.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record GabaritoSimuladoDto(
        UUID simuladoId,
        UUID disciplinaId,
        String titulo,
        BigDecimal notaMaxima,
        BigDecimal notaCorte,
        List<QuestaoGabaritoDto> questoes
) {
}
