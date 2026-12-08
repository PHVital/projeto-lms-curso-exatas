package br.edu.ifsp.lms.curadoria;

import br.edu.ifsp.lms.curadoria.api.*;
import br.edu.ifsp.lms.curadoria.entity.*;
import br.edu.ifsp.lms.curadoria.exception.*;
import br.edu.ifsp.lms.curadoria.repository.*;
import br.edu.ifsp.lms.curadoria.service.*;
import br.edu.ifsp.lms.curadoria.web.dto.*;
import br.edu.ifsp.lms.execucao.api.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimuladoCuradoriaServiceTest {

    @Mock
    private SimuladoCuradoriaRepository repository;

    @Mock
    private ExecucaoAvaliacaoPort execucaoPort;

    @InjectMocks
    private SimuladoCuradoriaService service;

    private CriarSimuladoRequest criarRequestValida(BigDecimal notaMaxima, BigDecimal pesoQ1, BigDecimal pesoQ2) {
        return new CriarSimuladoRequest(
                UUID.randomUUID(),
                "Simulado Cálculo II",
                notaMaxima,
                new BigDecimal("6.00"),
                null,
                null,
                List.of(
                        new CriarSimuladoRequest.QuestaoRequest(
                                "Qual a integral de x?",
                                pesoQ1,
                                List.of("Integrais"),
                                List.of(
                                        new CriarSimuladoRequest.AlternativaRequest("x^2/2 + C", true),
                                        new CriarSimuladoRequest.AlternativaRequest("2x", false)
                                )
                        ),
                        new CriarSimuladoRequest.QuestaoRequest(
                                "Qual a derivada de sin(x)?",
                                pesoQ2,
                                List.of("Derivadas", "Trigonometria"),
                                List.of(
                                        new CriarSimuladoRequest.AlternativaRequest("cos(x)", true),
                                        new CriarSimuladoRequest.AlternativaRequest("-sin(x)", false)
                                )
                        )
                )
        );
    }

    @Test
    void devePublicarSimuladoEDisponibilizarNaExecucaoSemExporGabarito() {
        when(repository.save(any(SimuladoCuradoriaEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        CriarSimuladoRequest req = criarRequestValida(
                new BigDecimal("10.00"), new BigDecimal("4.00"), new BigDecimal("6.00"));
        SimuladoCuradoriaResponse resp = service.publicarSimulado(req);

        ArgumentCaptor<DisponibilizarSimuladoCommand> captor = ArgumentCaptor.forClass(DisponibilizarSimuladoCommand.class);
        verify(execucaoPort).disponibilizarSimulado(captor.capture());

        DisponibilizarSimuladoCommand cmd = captor.getValue();
        assertThat(cmd.simuladoId()).isEqualTo(resp.simuladoId());
        assertThat(cmd.questoes()).hasSize(2);
        assertThat(resp.questoes().get(0).alternativas()).hasSize(2);
    }

    @Test
    void deveRejeitarSomaDosPesosDiferenteDaNotaMaxima() {
        CriarSimuladoRequest req = criarRequestValida(
                new BigDecimal("10.00"), new BigDecimal("4.00"), new BigDecimal("4.00"));

        assertThatThrownBy(() -> service.publicarSimulado(req))
                .isInstanceOf(CuradoriaRegraException.class)
                .hasMessage("A soma dos pesos das questões deve ser exatamente igual à nota máxima configurada");

        verifyNoInteractions(repository, execucaoPort);
    }

    @Test
    void deveValidarAlternativasETagsConformeHistoriasDeUsuario() {
        CriarSimuladoRequest semCorreta = new CriarSimuladoRequest(
                UUID.randomUUID(), "T", new BigDecimal("5.00"), new BigDecimal("3.00"), null, null,
                List.of(new CriarSimuladoRequest.QuestaoRequest(
                        "Q1", new BigDecimal("5.00"), List.of("Limites"),
                        List.of(
                                new CriarSimuladoRequest.AlternativaRequest("A", false),
                                new CriarSimuladoRequest.AlternativaRequest("B", false)
                        )))
        );
        assertThatThrownBy(() -> service.publicarSimulado(semCorreta))
                .isInstanceOf(CuradoriaRegraException.class);

        CriarSimuladoRequest tagsExcedidas = new CriarSimuladoRequest(
                UUID.randomUUID(), "T", new BigDecimal("5.00"), new BigDecimal("3.00"), null, null,
                List.of(new CriarSimuladoRequest.QuestaoRequest(
                        "Q1", new BigDecimal("5.00"), List.of("T1", "T2", "T3", "T4", "T5", "T6"),
                        List.of(
                                new CriarSimuladoRequest.AlternativaRequest("A", true),
                                new CriarSimuladoRequest.AlternativaRequest("B", false)
                        )))
        );
        assertThatThrownBy(() -> service.publicarSimulado(tagsExcedidas))
                .isInstanceOf(CuradoriaRegraException.class);
    }

    @Test
    void deveRetornarGabaritoOuLancar404QuandoNaoEncontrado() {
        UUID simuladoId = UUID.randomUUID();
        SimuladoCuradoriaEntity entity = new SimuladoCuradoriaEntity();
        entity.setId(simuladoId);
        entity.setDisciplinaId(UUID.randomUUID());
        entity.setTitulo("Simulado Física");
        entity.setNotaMaxima(new BigDecimal("10.00"));
        entity.setNotaCorte(new BigDecimal("6.00"));

        QuestaoCuradoriaEntity q = new QuestaoCuradoriaEntity();
        q.setId(UUID.randomUUID());
        q.setEnunciado("F = ?");
        q.setPeso(new BigDecimal("10.00"));
        q.setTags(List.of("Dinâmica"));

        UUID altCorreta = UUID.randomUUID();
        AlternativaCuradoriaEntity a1 = new AlternativaCuradoriaEntity();
        a1.setId(altCorreta);
        a1.setTexto("m*a");
        a1.setCorreta(true);
        q.adicionarAlternativa(a1);
        entity.adicionarQuestao(q);

        when(repository.findById(simuladoId)).thenReturn(Optional.of(entity));
        GabaritoSimuladoDto gabarito = service.obterGabarito(simuladoId);
        assertThat(gabarito.questoes().get(0).alternativaCorretaId()).isEqualTo(altCorreta);

        UUID inexistente = UUID.randomUUID();
        when(repository.findById(inexistente)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obterGabarito(inexistente))
                .isInstanceOf(SimuladoCuradoriaNaoEncontradoException.class);
    }
}
