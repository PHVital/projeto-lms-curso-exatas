package br.edu.ifsp.lms.curadoria.web.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SimuladoCuradoriaResponse(
        UUID simuladoId,
        UUID disciplinaId,
        String titulo,
        BigDecimal notaMaxima,
        BigDecimal notaCorte,
        Instant janelaInicio,
        Instant janelaFim,
        List<QuestaoResponse> questoes
) {
    public record QuestaoResponse(
            UUID questaoId,
            String enunciado,
            BigDecimal peso,
            List<String> tags,
            List<AlternativaResponse> alternativas
    ) {
    }

    public record AlternativaResponse(
            UUID alternativaId,
            String texto,
            boolean correta
    ) {
    }
}
