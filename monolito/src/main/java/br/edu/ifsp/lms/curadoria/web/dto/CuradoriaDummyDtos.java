package br.edu.ifsp.lms.curadoria.web.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.UUID;

public record CuradoriaDummyDtos() {

    public record TagRequest(@NotBlank String nome, String descricao) {
    }

    public record TagResponse(UUID tagId, String nome, String descricao) {
    }

    public record MaterialRequest(@NotBlank String titulo, @NotBlank String tipo, @NotBlank String url) {
    }

    public record MaterialResponse(UUID materialId, String titulo, String tipo, String url, String status) {
    }

    public record CuradoriaErrorResponse(int status, String erro, String mensagem, Instant timestamp) {
    }
}
