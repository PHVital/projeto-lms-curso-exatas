package br.edu.ifsp.lms.analytics.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "5. Analytics e Telemetria (Dummy)")
public class AnalyticsController {

    public record ProgressoAlunoResponse(
            UUID alunoId,
            int simuladosRealizados,
            BigDecimal mediaGeral,
            List<String> topicosFortes,
            List<String> topicosParaReforco
    ) {
    }

    public record DificuldadeTagItem(String tag, int percentualErro, int totalRespostas) {
    }

    public record DificuldadesDisciplinaResponse(
            UUID disciplinaId,
            List<DificuldadeTagItem> top3Dificuldades
    ) {
    }

    public record TelemetriaRespostaRequest(
            @NotNull UUID tentativaId,
            @NotNull UUID questaoId,
            @NotNull Long tempoSegundos,
            boolean acertou
    ) {
    }

    public record TelemetriaAceitaResponse(String status, Instant registradoEm) {
    }

    @GetMapping("/alunos/{alunoId}/progresso")
    public ProgressoAlunoResponse consultarProgressoDummy(@PathVariable UUID alunoId) {
        return new ProgressoAlunoResponse(
                alunoId,
                3,
                new BigDecimal("7.85"),
                List.of("Limites", "Matrizes"),
                List.of("Integrais por Partes", "Regra da Cadeia")
        );
    }

    @GetMapping("/disciplinas/{disciplinaId}/dificuldades")
    public DificuldadesDisciplinaResponse consultarDificuldadesDummy(@PathVariable UUID disciplinaId) {
        return new DificuldadesDisciplinaResponse(
                disciplinaId,
                List.of(
                        new DificuldadeTagItem("Integrais por Partes", 64, 120),
                        new DificuldadeTagItem("Regra da Cadeia", 52, 145),
                        new DificuldadeTagItem("Autovalores", 48, 98)
                )
        );
    }

    @PostMapping("/telemetria/respostas")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public TelemetriaAceitaResponse registrarTelemetriaDummy(@Valid @RequestBody TelemetriaRespostaRequest req) {
        return new TelemetriaAceitaResponse("ACEITO_DUMMY", Instant.now());
    }
}
