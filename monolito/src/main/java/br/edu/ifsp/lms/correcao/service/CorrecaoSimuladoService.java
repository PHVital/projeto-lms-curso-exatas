package br.edu.ifsp.lms.correcao.service;

import br.edu.ifsp.lms.correcao.web.dto.*;
import br.edu.ifsp.lms.curadoria.api.*;
import br.edu.ifsp.lms.execucao.api.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class CorrecaoSimuladoService {

    private static final BigDecimal CEM = new BigDecimal("100");
    private static final BigDecimal LIMIAR_EXCELENTE = new BigDecimal("80.00");

    private final ExecucaoAvaliacaoPort execucaoPort;
    private final CuradoriaSimuladoPort curadoriaPort;

    public CorrecaoSimuladoService(
            ExecucaoAvaliacaoPort execucaoPort,
            CuradoriaSimuladoPort curadoriaPort
    ) {
        this.execucaoPort = execucaoPort;
        this.curadoriaPort = curadoriaPort;
    }

    public CorrecaoTentativaResponse corrigirTentativa(UUID tentativaId) {
        TentativaParaCorrecaoDto tentativa = execucaoPort.obterTentativaParaCorrecao(tentativaId);
        GabaritoSimuladoDto gabarito = curadoriaPort.obterGabarito(tentativa.simuladoId());

        Map<UUID, UUID> respostasPorQuestao = new HashMap<>();
        for (RespostaRegistradaDto resp : tentativa.respostas()) {
            respostasPorQuestao.put(resp.questaoId(), resp.alternativaId());
        }

        BigDecimal notaObtida = BigDecimal.ZERO;
        int totalAcertos = 0;
        int totalEmBranco = 0;
        Set<String> tagsRevisao = new LinkedHashSet<>();
        List<CorrecaoTentativaResponse.DetalheQuestaoCorrigida> detalhes = new ArrayList<>();

        for (QuestaoGabaritoDto questao : gabarito.questoes()) {
            UUID marcada = respostasPorQuestao.get(questao.questaoId());
            boolean emBranco = marcada == null;
            boolean acertou = !emBranco && marcada.equals(questao.alternativaCorretaId());

            if (emBranco) {
                totalEmBranco++;
            }
            if (acertou) {
                totalAcertos++;
                notaObtida = notaObtida.add(questao.peso());
            } else {
                tagsRevisao.addAll(questao.tags());
            }

            detalhes.add(new CorrecaoTentativaResponse.DetalheQuestaoCorrigida(
                    questao.questaoId(),
                    marcada,
                    questao.alternativaCorretaId(),
                    acertou,
                    emBranco,
                    questao.peso(),
                    questao.tags()
            ));
        }

        BigDecimal notaFinal = notaObtida.setScale(2, RoundingMode.HALF_UP);
        BigDecimal percentualAcerto = notaFinal
                .multiply(CEM)
                .divide(gabarito.notaMaxima(), 2, RoundingMode.HALF_UP);

        String classificacao;
        String mensagemFeedback;
        if (percentualAcerto.compareTo(LIMIAR_EXCELENTE) >= 0) {
            classificacao = "EXCELENTE";
            mensagemFeedback = "Excelente! Você demonstrou alto domínio sobre os tópicos avaliados.";
        } else if (notaFinal.compareTo(gabarito.notaCorte()) >= 0) {
            classificacao = "NA_MEDIA";
            mensagemFeedback = "Bom trabalho. Você está na média, mas ainda pode aperfeiçoar alguns conceitos.";
        } else {
            classificacao = "ABAIXO_DO_ESPERADO";
            mensagemFeedback = "Atenção. Seu desempenho ficou abaixo do esperado. "
                    + "Recomendamos focar na revisão dos conteúdos com maior índice de erro.";
        }

        return new CorrecaoTentativaResponse(
                tentativa.tentativaId(),
                tentativa.simuladoId(),
                tentativa.alunoId(),
                tentativa.status(),
                notaFinal,
                gabarito.notaMaxima().setScale(2, RoundingMode.HALF_UP),
                gabarito.notaCorte().setScale(2, RoundingMode.HALF_UP),
                percentualAcerto,
                gabarito.questoes().size(),
                totalAcertos,
                totalEmBranco,
                classificacao,
                mensagemFeedback,
                List.copyOf(tagsRevisao),
                detalhes
        );
    }
}
