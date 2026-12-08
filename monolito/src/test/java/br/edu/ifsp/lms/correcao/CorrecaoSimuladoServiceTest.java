package br.edu.ifsp.lms.correcao;

import br.edu.ifsp.lms.correcao.service.*;
import br.edu.ifsp.lms.correcao.web.dto.*;
import br.edu.ifsp.lms.curadoria.api.*;
import br.edu.ifsp.lms.execucao.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CorrecaoSimuladoServiceTest {

    @Mock
    private ExecucaoAvaliacaoPort execucaoPort;

    @Mock
    private CuradoriaSimuladoPort curadoriaPort;

    @InjectMocks
    private CorrecaoSimuladoService service;

    private GabaritoSimuladoDto gabaritoPadrao(
            UUID simuladoId,
            UUID q1, UUID c1,
            UUID q2, UUID c2,
            UUID q3, UUID c3
    ) {
        return new GabaritoSimuladoDto(
                simuladoId,
                UUID.randomUUID(),
                "Simulado Exatas",
                new BigDecimal("10.00"),
                new BigDecimal("6.00"),
                List.of(
                        new QuestaoGabaritoDto(q1, "Q1", new BigDecimal("5.00"), c1, List.of("Derivadas")),
                        new QuestaoGabaritoDto(q2, "Q2", new BigDecimal("3.00"), c2, List.of("Integrais")),
                        new QuestaoGabaritoDto(q3, "Q3", new BigDecimal("2.00"), c3, List.of("Matrizes", "Integrais"))
                )
        );
    }

    @Test
    void deveClassificarComoExcelenteQuandoPercentualMaiorOuIgualA80() {
        UUID simuladoId = UUID.randomUUID();
        UUID tentativaId = UUID.randomUUID();
        UUID alunoId = UUID.randomUUID();
        UUID q1 = UUID.randomUUID(), c1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID(), c2 = UUID.randomUUID();
        UUID q3 = UUID.randomUUID(), c3 = UUID.randomUUID();

        when(curadoriaPort.obterGabarito(simuladoId))
                .thenReturn(gabaritoPadrao(simuladoId, q1, c1, q2, c2, q3, c3));
        when(execucaoPort.obterTentativaParaCorrecao(tentativaId)).thenReturn(new TentativaParaCorrecaoDto(
                tentativaId, simuladoId, alunoId, "SUBMETIDA", Instant.now(), Instant.now(), true,
                List.of(new RespostaRegistradaDto(q1, c1), new RespostaRegistradaDto(q2, c2))
        ));

        CorrecaoTentativaResponse resp = service.corrigirTentativa(tentativaId);
        assertThat(resp.notaObtida()).isEqualByComparingTo("8.00");
        assertThat(resp.percentualAcerto()).isEqualByComparingTo("80.00");
        assertThat(resp.totalAcertos()).isEqualTo(2);
        assertThat(resp.totalEmBranco()).isEqualTo(1);
        assertThat(resp.classificacao()).isEqualTo("EXCELENTE");
        assertThat(resp.mensagemFeedback())
                .isEqualTo("Excelente! Você demonstrou alto domínio sobre os tópicos avaliados.");
        assertThat(resp.tagsParaRevisao()).containsExactly("Matrizes", "Integrais");
    }

    @Test
    void deveClassificarComoNaMediaEAbaixoDoEsperadoConformeNotaDeCorte() {
        UUID simuladoId = UUID.randomUUID();
        UUID q1 = UUID.randomUUID(), c1 = UUID.randomUUID();
        UUID q2 = UUID.randomUUID(), c2 = UUID.randomUUID();
        UUID q3 = UUID.randomUUID(), c3 = UUID.randomUUID();

        when(curadoriaPort.obterGabarito(simuladoId))
                .thenReturn(gabaritoPadrao(simuladoId, q1, c1, q2, c2, q3, c3));

        UUID tentativaMedia = UUID.randomUUID();
        when(execucaoPort.obterTentativaParaCorrecao(tentativaMedia)).thenReturn(new TentativaParaCorrecaoDto(
                tentativaMedia, simuladoId, UUID.randomUUID(), "SUBMETIDA", Instant.now(), Instant.now(), false,
                List.of(
                        new RespostaRegistradaDto(q1, c1),
                        new RespostaRegistradaDto(q2, UUID.randomUUID()),
                        new RespostaRegistradaDto(q3, c3)
                )
        ));
        CorrecaoTentativaResponse media = service.corrigirTentativa(tentativaMedia);
        assertThat(media.notaObtida()).isEqualByComparingTo("7.00");
        assertThat(media.classificacao()).isEqualTo("NA_MEDIA");
        assertThat(media.mensagemFeedback())
                .isEqualTo("Bom trabalho. Você está na média, mas ainda pode aperfeiçoar alguns conceitos.");

        UUID tentativaBaixa = UUID.randomUUID();
        when(execucaoPort.obterTentativaParaCorrecao(tentativaBaixa)).thenReturn(new TentativaParaCorrecaoDto(
                tentativaBaixa, simuladoId, UUID.randomUUID(), "EXPIRADA", Instant.now(), null, false,
                List.of(new RespostaRegistradaDto(q1, c1))
        ));
        CorrecaoTentativaResponse baixa = service.corrigirTentativa(tentativaBaixa);
        assertThat(baixa.notaObtida()).isEqualByComparingTo("5.00");
        assertThat(baixa.classificacao()).isEqualTo("ABAIXO_DO_ESPERADO");
        assertThat(baixa.mensagemFeedback())
                .isEqualTo("Atenção. Seu desempenho ficou abaixo do esperado. "
                        + "Recomendamos focar na revisão dos conteúdos com maior índice de erro.");
    }
}
