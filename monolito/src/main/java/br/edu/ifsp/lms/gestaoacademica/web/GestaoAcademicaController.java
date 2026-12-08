package br.edu.ifsp.lms.gestaoacademica.web;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/academico")
@Tag(name = "1. Gestão Acadêmica e Identidade (Dummy)")
public class GestaoAcademicaController {

    public record LoginRequest(@NotBlank @Email String email, @NotBlank String senha) {
    }

    public record LoginResponse(UUID usuarioId, String nome, String perfil, String tokenJwt) {
    }

    public record DisciplinaResponse(UUID disciplinaId, String codigo, String nome, String curso) {
    }

    public record MatriculaRequest(@NotNull UUID alunoId) {
    }

    public record MatriculaResponse(UUID matriculaId, UUID disciplinaId, UUID alunoId, String status) {
    }

    @PostMapping("/auth/login")
    public LoginResponse loginDummy(@Valid @RequestBody LoginRequest req) {
        String perfil = req.email().toLowerCase().contains("prof") ? "PROFESSOR" : "ALUNO";
        return new LoginResponse(
                UUID.fromString("33333333-3333-3333-3333-333333333301"),
                "Usuário Exemplo (" + perfil + ")",
                perfil,
                "dummy-jwt-token-exatas-2026"
        );
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> listarDisciplinasDummy() {
        return List.of(
                new DisciplinaResponse(
                        UUID.fromString("44444444-4444-4444-4444-444444444401"),
                        "CALC1",
                        "Cálculo Diferencial e Integral I",
                        "Engenharia / Exatas"
                ),
                new DisciplinaResponse(
                        UUID.fromString("44444444-4444-4444-4444-444444444402"),
                        "ALGLIN",
                        "Álgebra Linear",
                        "Ciências Exatas"
                )
        );
    }

    @PostMapping("/disciplinas/{disciplinaId}/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricularAlunoDummy(
            @PathVariable UUID disciplinaId,
            @Valid @RequestBody MatriculaRequest req
    ) {
        return new MatriculaResponse(
                UUID.randomUUID(),
                disciplinaId,
                req.alunoId(),
                "MATRICULA_ATIVA_DUMMY"
        );
    }
}
