package br.edu.ifsp.lms.correcao.web.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CorrecaoTentativaResponse(
        UUID tentativaId,
        UUID simuladoId,
        UUID alunoId,
        String statusTentativa,
        BigDecimal notaObtida,
        BigDecimal notaMaxima,
        BigDecimal notaCorte,
        BigDecimal percentualAcerto,
        int totalQuestoes,
        int totalAcertos,
        int totalEmBranco,
        String classificacao,
        String mensagemFeedback,
        List<String> tagsParaRevisao,
        List<DetalheQuestaoCorrigida> detalhesQuestoes
) {
    public record DetalheQuestaoCorrigida(
            UUID questaoId,
            UUID alternativaMarcadaId,
            UUID alternativaCorretaId,
            boolean acertou,
            boolean emBranco,
            BigDecimal pesoQuestao,
            List<String> tags
    ) {
    }
}
