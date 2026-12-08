package br.edu.ifsp.lms.correcao.web.dto;

import java.util.List;
import java.util.UUID;

public record RecomendacaoMaterialResponse(
        UUID materialId,
        String titulo,
        String tipo,
        String tagRelacionada,
        String url,
        List<String> observacoes
) {
}
