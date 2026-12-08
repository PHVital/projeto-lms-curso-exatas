package br.edu.ifsp.lms.curadoria.service;

import br.edu.ifsp.lms.curadoria.api.*;
import br.edu.ifsp.lms.curadoria.entity.*;
import br.edu.ifsp.lms.curadoria.exception.*;
import br.edu.ifsp.lms.curadoria.repository.*;
import br.edu.ifsp.lms.curadoria.web.dto.*;
import br.edu.ifsp.lms.execucao.api.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class SimuladoCuradoriaService implements CuradoriaSimuladoPort {

    private final SimuladoCuradoriaRepository repository;
    private final ExecucaoAvaliacaoPort execucaoPort;

    public SimuladoCuradoriaService(
            SimuladoCuradoriaRepository repository,
            ExecucaoAvaliacaoPort execucaoPort
    ) {
        this.repository = repository;
        this.execucaoPort = execucaoPort;
    }

    @Transactional
    public SimuladoCuradoriaResponse publicarSimulado(CriarSimuladoRequest req) {
        validarSimulado(req);

        SimuladoCuradoriaEntity simulado = new SimuladoCuradoriaEntity();
        simulado.setId(UUID.randomUUID());
        simulado.setDisciplinaId(req.disciplinaId());
        simulado.setTitulo(req.titulo().trim());
        simulado.setNotaMaxima(req.notaMaxima());
        simulado.setNotaCorte(req.notaCorte());
        simulado.setJanelaInicio(req.janelaInicio());
        simulado.setJanelaFim(req.janelaFim());

        for (CriarSimuladoRequest.QuestaoRequest qReq : req.questoes()) {
            QuestaoCuradoriaEntity questao = new QuestaoCuradoriaEntity();
            questao.setId(UUID.randomUUID());
            questao.setEnunciado(qReq.enunciado().trim());
            questao.setPeso(qReq.peso());
            questao.setTags(qReq.tags().stream().map(String::trim).toList());

            for (CriarSimuladoRequest.AlternativaRequest aReq : qReq.alternativas()) {
                AlternativaCuradoriaEntity alt = new AlternativaCuradoriaEntity();
                alt.setId(UUID.randomUUID());
                alt.setTexto(aReq.texto().trim());
                alt.setCorreta(aReq.correta());
                questao.adicionarAlternativa(alt);
            }
            simulado.adicionarQuestao(questao);
        }

        SimuladoCuradoriaEntity salvo = repository.save(simulado);
        execucaoPort.disponibilizarSimulado(toDisponibilizarCommand(salvo));
        return toResponse(salvo);
    }

    @Transactional(readOnly = true)
    public SimuladoCuradoriaResponse buscarPorId(UUID simuladoId) {
        SimuladoCuradoriaEntity simulado = repository.findById(simuladoId)
                .orElseThrow(() -> new SimuladoCuradoriaNaoEncontradoException(simuladoId));
        return toResponse(simulado);
    }

    @Override
    @Transactional(readOnly = true)
    public GabaritoSimuladoDto obterGabarito(UUID simuladoId) {
        SimuladoCuradoriaEntity simulado = repository.findById(simuladoId)
                .orElseThrow(() -> new SimuladoCuradoriaNaoEncontradoException(simuladoId));

        List<QuestaoGabaritoDto> questoes = simulado.getQuestoes().stream()
                .map(q -> {
                    UUID corretaId = q.getAlternativas().stream()
                            .filter(AlternativaCuradoriaEntity::isCorreta)
                            .map(AlternativaCuradoriaEntity::getId)
                            .findFirst()
                            .orElseThrow(() -> new CuradoriaRegraException("Questão sem alternativa correta cadastrada."));
                    return new QuestaoGabaritoDto(
                            q.getId(),
                            q.getEnunciado(),
                            q.getPeso(),
                            corretaId,
                            List.copyOf(q.getTags())
                    );
                })
                .toList();

        return new GabaritoSimuladoDto(
                simulado.getId(),
                simulado.getDisciplinaId(),
                simulado.getTitulo(),
                simulado.getNotaMaxima(),
                simulado.getNotaCorte(),
                questoes
        );
    }

    private void validarSimulado(CriarSimuladoRequest req) {
        if (req.notaMaxima() == null || req.notaMaxima().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CuradoriaRegraException("Nota máxima deve ser maior que zero.");
        }
        if (req.notaCorte() == null
                || req.notaCorte().compareTo(BigDecimal.ZERO) < 0
                || req.notaCorte().compareTo(req.notaMaxima()) > 0) {
            throw new CuradoriaRegraException("Nota de corte deve estar entre zero e a nota máxima.");
        }
        if (req.janelaInicio() != null && req.janelaFim() != null && req.janelaInicio().isAfter(req.janelaFim())) {
            throw new CuradoriaRegraException("Data de início da janela não pode ser posterior ao fim.");
        }
        if (req.questoes() == null || req.questoes().isEmpty()) {
            throw new CuradoriaRegraException("O simulado deve conter pelo menos uma questão.");
        }

        BigDecimal somaPesos = BigDecimal.ZERO;
        for (CriarSimuladoRequest.QuestaoRequest q : req.questoes()) {
            if (q.enunciado() == null || q.enunciado().isBlank()) {
                throw new CuradoriaRegraException("Enunciado da questão não pode ser vazio.");
            }
            if (q.peso() == null || q.peso().compareTo(BigDecimal.ZERO) <= 0) {
                throw new CuradoriaRegraException("O peso de cada questão deve ser positivo.");
            }
            somaPesos = somaPesos.add(q.peso());

            if (q.tags() == null || q.tags().isEmpty() || q.tags().size() > 5
                    || q.tags().stream().anyMatch(t -> t == null || t.isBlank())) {
                throw new CuradoriaRegraException("Cada questão deve possuir entre 1 e 5 tags válidas.");
            }

            if (q.alternativas() == null || q.alternativas().size() < 2 || q.alternativas().size() > 5
                    || q.alternativas().stream().anyMatch(a -> a.texto() == null || a.texto().isBlank())) {
                throw new CuradoriaRegraException("Cada questão deve possuir entre 2 e 5 alternativas preenchidas.");
            }

            long qtdCorretas = q.alternativas().stream().filter(CriarSimuladoRequest.AlternativaRequest::correta).count();
            if (qtdCorretas != 1) {
                throw new CuradoriaRegraException("Cada questão deve possuir exatamente 1 alternativa correta.");
            }
        }

        if (somaPesos.compareTo(req.notaMaxima()) != 0) {
            throw new CuradoriaRegraException(
                    "A soma dos pesos das questões deve ser exatamente igual à nota máxima configurada"
            );
        }
    }

    private DisponibilizarSimuladoCommand toDisponibilizarCommand(SimuladoCuradoriaEntity simulado) {
        List<QuestaoDisponibilizadaDto> questoes = simulado.getQuestoes().stream()
                .map(q -> new QuestaoDisponibilizadaDto(
                        q.getId(),
                        q.getEnunciado(),
                        q.getAlternativas().stream()
                                .map(a -> new AlternativaDisponibilizadaDto(a.getId(), a.getTexto()))
                                .toList()
                ))
                .toList();

        return new DisponibilizarSimuladoCommand(
                simulado.getId(),
                simulado.getDisciplinaId(),
                simulado.getTitulo(),
                simulado.getJanelaInicio(),
                simulado.getJanelaFim(),
                questoes
        );
    }

    private SimuladoCuradoriaResponse toResponse(SimuladoCuradoriaEntity simulado) {
        List<SimuladoCuradoriaResponse.QuestaoResponse> questoes = simulado.getQuestoes().stream()
                .map(q -> new SimuladoCuradoriaResponse.QuestaoResponse(
                        q.getId(),
                        q.getEnunciado(),
                        q.getPeso(),
                        List.copyOf(q.getTags()),
                        q.getAlternativas().stream()
                                .map(a -> new SimuladoCuradoriaResponse.AlternativaResponse(
                                        a.getId(),
                                        a.getTexto(),
                                        a.isCorreta()
                                ))
                                .toList()
                ))
                .toList();

        return new SimuladoCuradoriaResponse(
                simulado.getId(),
                simulado.getDisciplinaId(),
                simulado.getTitulo(),
                simulado.getNotaMaxima(),
                simulado.getNotaCorte(),
                simulado.getJanelaInicio(),
                simulado.getJanelaFim(),
                questoes
        );
    }
}
