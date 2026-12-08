package br.edu.ifsp.lms.correcao.web;

import br.edu.ifsp.lms.correcao.service.*;
import br.edu.ifsp.lms.correcao.web.dto.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/correcao")
@Tag(name = "4. Correção e Recomendação")
public class CorrecaoController {

    private final CorrecaoSimuladoService correcaoService;

    public CorrecaoController(CorrecaoSimuladoService correcaoService) {
        this.correcaoService = correcaoService;
    }

    @PostMapping("/tentativas/{tentativaId}/corrigir")
    public CorrecaoTentativaResponse corrigirTentativa(@PathVariable UUID tentativaId) {
        return correcaoService.corrigirTentativa(tentativaId);
    }

    @GetMapping("/recomendacoes")
    public List<RecomendacaoMaterialResponse> listarRecomendacoesDummy(
            @RequestParam(required = false) String tag
    ) {
        List<RecomendacaoMaterialResponse> base = List.of(
                new RecomendacaoMaterialResponse(
                        UUID.fromString("22222222-2222-2222-2222-222222222201"),
                        "Guia Prático de Derivadas e Regra da Cadeia",
                        "PDF",
                        "Derivadas",
                        "https://lms.ifsp.edu.br/materiais/derivadas.pdf",
                        List.of("Recomendação dummy para revisão de tópicos com erro")
                ),
                new RecomendacaoMaterialResponse(
                        UUID.fromString("22222222-2222-2222-2222-222222222202"),
                        "Videoaula: Técnicas de Integração por Substituição",
                        "VIDEO",
                        "Integrais",
                        "https://lms.ifsp.edu.br/materiais/integrais-video",
                        List.of("Recomendação dummy com exercícios resolvidos")
                ),
                new RecomendacaoMaterialResponse(
                        UUID.fromString("22222222-2222-2222-2222-222222222203"),
                        "Lista Comentada de Álgebra Linear e Matrizes",
                        "PDF",
                        "Matrizes",
                        "https://lms.ifsp.edu.br/materiais/matrizes.pdf",
                        List.of("Recomendação dummy de apoio em Exatas")
                )
        );

        if (tag == null || tag.isBlank()) {
            return base;
        }
        return base.stream()
                .filter(m -> m.tagRelacionada().equalsIgnoreCase(tag.trim()))
                .toList();
    }
}
