package br.edu.ifsp.lms.curadoria.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CriarSimuladoRequest(
        @NotNull UUID disciplinaId,
        @NotBlank String titulo,
        @NotNull @DecimalMin("0.01") BigDecimal notaMaxima,
        @NotNull @DecimalMin("0.00") BigDecimal notaCorte,
        Instant janelaInicio,
        Instant janelaFim,
        @NotEmpty @Valid List<QuestaoRequest> questoes
) {
    public record QuestaoRequest(
            @NotBlank String enunciado,
            @NotNull @DecimalMin("0.01") BigDecimal peso,
            @NotEmpty List<@NotBlank String> tags,
            @NotEmpty @Valid List<AlternativaRequest> alternativas
    ) {
    }

    public record AlternativaRequest(
            @NotBlank String texto,
            boolean correta
    ) {
    }
}
