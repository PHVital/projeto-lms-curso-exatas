package br.edu.ifsp.lms.curadoria.api;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record QuestaoGabaritoDto(
        UUID questaoId,
        String enunciado,
        BigDecimal peso,
        UUID alternativaCorretaId,
        List<String> tags
) {
}
