package br.edu.ifsp.lms.curadoria.web;

import br.edu.ifsp.lms.curadoria.service.*;
import br.edu.ifsp.lms.curadoria.web.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/curadoria")
@Tag(name = "2. Autoria e Curadoria")
public class CuradoriaController {

    private final SimuladoCuradoriaService curadoriaService;

    public CuradoriaController(SimuladoCuradoriaService curadoriaService) {
        this.curadoriaService = curadoriaService;
    }

    @PostMapping("/simulados")
    @ResponseStatus(HttpStatus.CREATED)
    public SimuladoCuradoriaResponse publicarSimulado(@Valid @RequestBody CriarSimuladoRequest req) {
        return curadoriaService.publicarSimulado(req);
    }

    @GetMapping("/simulados/{simuladoId}")
    public SimuladoCuradoriaResponse buscarSimulado(@PathVariable UUID simuladoId) {
        return curadoriaService.buscarPorId(simuladoId);
    }

    @GetMapping("/tags")
    public List<CuradoriaDummyDtos.TagResponse> listarTagsDummy() {
        return List.of(
                new CuradoriaDummyDtos.TagResponse(
                        UUID.fromString("11111111-1111-1111-1111-111111111101"),
                        "Derivadas",
                        "Regras de derivação, regra da cadeia e otimização"
                ),
                new CuradoriaDummyDtos.TagResponse(
                        UUID.fromString("11111111-1111-1111-1111-111111111102"),
                        "Integrais",
                        "Integrais definidas, indefinidas e cálculo de áreas"
                ),
                new CuradoriaDummyDtos.TagResponse(
                        UUID.fromString("11111111-1111-1111-1111-111111111103"),
                        "Matrizes",
                        "Sistemas lineares, determinantes e autovalores"
                )
        );
    }

    @PostMapping("/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public CuradoriaDummyDtos.TagResponse criarTagDummy(@Valid @RequestBody CuradoriaDummyDtos.TagRequest req) {
        return new CuradoriaDummyDtos.TagResponse(UUID.randomUUID(), req.nome(), req.descricao());
    }

    @PostMapping("/materiais")
    @ResponseStatus(HttpStatus.CREATED)
    public CuradoriaDummyDtos.MaterialResponse cadastrarMaterialDummy(
            @Valid @RequestBody CuradoriaDummyDtos.MaterialRequest req
    ) {
        return new CuradoriaDummyDtos.MaterialResponse(
                UUID.randomUUID(),
                req.titulo(),
                req.tipo(),
                req.url(),
                "PUBLICADO_DUMMY"
        );
    }
}
